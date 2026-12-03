package com.tripwarroom.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.BudgetSummaryResponse;
import com.tripwarroom.dto.CreateExpenseRequest;
import com.tripwarroom.dto.MemberBalanceResponse;
import com.tripwarroom.dto.SetBudgetRequest;
import com.tripwarroom.entity.TripBudget;
import com.tripwarroom.entity.TripExpense;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.TripBudgetService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips/rooms/{roomId}/budget")
@Validated
public class TripBudgetController {

    private final TripBudgetService budgetService;
    private final UserRepository userRepository;

    public TripBudgetController(
            TripBudgetService budgetService,
            UserRepository userRepository) {

        this.budgetService = budgetService;
        this.userRepository = userRepository;
    }

    // Set or update budget
    @PutMapping
    public Mono<TripBudget> setBudget(
            @PathVariable Long roomId,
            @Valid @RequestBody SetBudgetRequest request,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        budgetService.setBudget(roomId, userId, request));
    }

    // Get budget
    @GetMapping
    public Mono<TripBudget> getBudget(
            @PathVariable Long roomId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        budgetService.getBudget(roomId, userId));
    }

    // Add expense
    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TripExpense> createExpense(
            @PathVariable Long roomId,
            @Valid @RequestBody CreateExpenseRequest request,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        budgetService.createExpense(roomId, userId, request));
    }

    // Get room expenses
    @GetMapping("/expenses")
    public Flux<TripExpense> getExpenses(
            @PathVariable Long roomId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMapMany(userId ->
                        budgetService.getExpenses(roomId, userId));
    }

    // Get budget summary
    @GetMapping("/summary")
    public Mono<BudgetSummaryResponse> getBudgetSummary(
            @PathVariable Long roomId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        budgetService.getBudgetSummary(roomId, userId));
    }

    // Get member-wise balances
    @GetMapping("/balances")
    public Flux<MemberBalanceResponse> getMemberBalances(
            @PathVariable Long roomId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMapMany(userId ->
                        budgetService.getMemberBalances(roomId, userId));
    }

    // Resolve authenticated user
    private Mono<Long> getUserId(
            JwtAuthenticationToken authentication) {

        return userRepository
                .findByEmail(authentication.getToken().getSubject())
                .map(user -> user.getId());
    }
}
