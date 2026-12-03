package com.tripwarroom.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.dto.BudgetSummaryResponse;
import com.tripwarroom.dto.CreateExpenseRequest;
import com.tripwarroom.dto.MemberBalanceResponse;
import com.tripwarroom.dto.SetBudgetRequest;

import com.tripwarroom.entity.TripBudget;
import com.tripwarroom.entity.TripExpense;
import com.tripwarroom.entity.TripExpenseSplit;
import com.tripwarroom.entity.TripRoomMember;

import com.tripwarroom.repository.TripBudgetRepository;
import com.tripwarroom.repository.TripExpenseRepository;
import com.tripwarroom.repository.TripExpenseSplitRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TripBudgetService {

    private final TripBudgetRepository budgetRepository;
    private final TripExpenseRepository expenseRepository;
    private final TripExpenseSplitRepository splitRepository;
    private final TripRoomRepository roomRepository;
    private final TripRoomMemberRepository memberRepository;

    public TripBudgetService(
            TripBudgetRepository budgetRepository,
            TripExpenseRepository expenseRepository,
            TripExpenseSplitRepository splitRepository,
            TripRoomRepository roomRepository,
            TripRoomMemberRepository memberRepository) {

        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.splitRepository = splitRepository;
        this.roomRepository = roomRepository;
        this.memberRepository = memberRepository;
    }

    // Set or update room budget
    @Transactional
    public Mono<TripBudget> setBudget(
            Long roomId,
            Long userId,
            SetBudgetRequest request) {

        return requireEditor(roomId, userId)
                .then(budgetRepository.findByRoomId(roomId)
                        .defaultIfEmpty(new TripBudget()))
                .flatMap(budget -> {

                    LocalDateTime now = LocalDateTime.now();

                    budget.setRoomId(roomId);
                    budget.setTotalBudget(request.getTotalBudget());

                    String currency = request.getCurrency();

                    budget.setCurrency(
                            currency == null || currency.isBlank()
                                    ? "INR"
                                    : currency.trim().toUpperCase()
                    );

                    if (budget.getCreatedAt() == null) {
                        budget.setCreatedAt(now);
                    }

                    budget.setUpdatedAt(now);

                    return budgetRepository.save(budget);
                });
    }

    // Get room budget
    public Mono<TripBudget> getBudget(
            Long roomId,
            Long userId) {

        return requireMember(roomId, userId)
                .then(budgetRepository.findByRoomId(roomId)
                        .switchIfEmpty(Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Budget not found for this room"
                                )
                        )));
    }

    // Create expense and automatically split equally
    @Transactional
    public Mono<TripExpense> createExpense(
            Long roomId,
            Long userId,
            CreateExpenseRequest request) {

        return requireMember(roomId, userId)
                .then(memberRepository.findByRoomId(roomId).collectList())
                .flatMap(members -> {

                    if (members.isEmpty()) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Room has no members"
                        ));
                    }

                    LocalDateTime now = LocalDateTime.now();

                    TripExpense expense = new TripExpense();

                    expense.setRoomId(roomId);
                    expense.setTitle(request.getTitle());
                    expense.setDescription(request.getDescription());
                    expense.setAmount(request.getAmount());
                    expense.setCategory(request.getCategory());
                    expense.setPaidBy(userId);

                    expense.setExpenseDate(
                            request.getExpenseDate() != null
                                    ? request.getExpenseDate()
                                    : now
                    );

                    expense.setCreatedAt(now);

                    return expenseRepository.save(expense)
                            .flatMap(savedExpense -> {

                                List<TripExpenseSplit> splits =
                                        createEqualSplits(
                                                savedExpense,
                                                members
                                        );

                                return splitRepository.saveAll(splits)
                                        .then(Mono.just(savedExpense));
                            });
                });
    }

    // Get all expenses in a room
    public Flux<TripExpense> getExpenses(
            Long roomId,
            Long userId) {

        return requireMember(roomId, userId)
                .thenMany(
                        expenseRepository
                                .findByRoomIdOrderByExpenseDateDesc(roomId)
                );
    }

    // Get budget summary
    public Mono<BudgetSummaryResponse> getBudgetSummary(
            Long roomId,
            Long userId) {

        return requireMember(roomId, userId)
                .then(budgetRepository.findByRoomId(roomId)
                        .switchIfEmpty(Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Budget not found for this room"
                                )
                        )))
                .flatMap(budget ->
                        expenseRepository
                                .findByRoomIdOrderByExpenseDateDesc(roomId)
                                .map(TripExpense::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .map(totalSpent -> {

                                    BigDecimal remaining =
                                            budget.getTotalBudget()
                                                    .subtract(totalSpent);

                                    return new BudgetSummaryResponse(
                                            budget.getTotalBudget(),
                                            totalSpent,
                                            remaining,
                                            budget.getCurrency()
                                    );
                                })
                );
    }

    // Get individual member balances
    public Flux<MemberBalanceResponse> getMemberBalances(
            Long roomId,
            Long userId) {

        return requireMember(roomId, userId)
                .thenMany(memberRepository.findByRoomId(roomId))
                .flatMap(member -> {

                    Long memberId = member.getUserId();

                    Mono<BigDecimal> totalPaid =
                            expenseRepository.findByRoomId(roomId)
                                    .filter(expense ->
                                            expense.getPaidBy().equals(memberId))
                                    .map(TripExpense::getAmount)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                    Mono<BigDecimal> totalShare =
                            splitRepository.findByUserId(memberId)
                                    .filterWhen(split ->
                                            expenseRepository
                                                    .findById(split.getExpenseId())
                                                    .map(expense ->
                                                            expense.getRoomId()
                                                                    .equals(roomId)))
                                    .map(TripExpenseSplit::getShareAmount)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return Mono.zip(totalPaid, totalShare)
                            .map(result -> new MemberBalanceResponse(
                                    memberId,
                                    result.getT1(),
                                    result.getT2(),
                                    result.getT1().subtract(result.getT2())
                            ));
                });
    }

    // Create equal splits with accurate currency rounding
    private List<TripExpenseSplit> createEqualSplits(
            TripExpense expense,
            List<TripRoomMember> members) {

        List<TripExpenseSplit> splits = new ArrayList<>();

        long totalCents = expense.getAmount()
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        long baseShare = totalCents / members.size();
        long remainder = totalCents % members.size();

        for (int i = 0; i < members.size(); i++) {

            long memberCents =
                    baseShare + (i < remainder ? 1 : 0);

            TripExpenseSplit split = new TripExpenseSplit();

            split.setExpenseId(expense.getId());
            split.setUserId(members.get(i).getUserId());

            split.setShareAmount(
                    BigDecimal.valueOf(memberCents, 2)
            );

            splits.add(split);
        }

        return splits;
    }

    // Check room membership
    private Mono<TripRoomMember> requireMember(
            Long roomId,
            Long userId) {

        return roomRepository.existsById(roomId)
                .flatMap(exists -> {

                    if (!exists) {
                        return Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Trip room not found"
                                )
                        );
                    }

                    return memberRepository
                            .findByRoomIdAndUserId(roomId, userId)
                            .switchIfEmpty(Mono.error(
                                    new ResponseStatusException(
                                            HttpStatus.FORBIDDEN,
                                            "You are not a member of this room"
                                    )
                            ));
                });
    }

    // Only leaders and planners can manage budget
    private Mono<Void> requireEditor(
            Long roomId,
            Long userId) {

        return requireMember(roomId, userId)
                .flatMap(member -> {

                    String role = member.getRole();

                    if (!"LEADER".equalsIgnoreCase(role)
                            && !"PLANNER".equalsIgnoreCase(role)) {

                        return Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Only leaders and planners can manage the budget"
                                )
                        );
                    }

                    return Mono.empty();
                });
    }
}
