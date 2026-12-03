package com.tripwarroom.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.dto.CreatePollRequest;
import com.tripwarroom.entity.TripPoll;
import com.tripwarroom.entity.TripPollOption;
import com.tripwarroom.entity.TripPollVote;
import com.tripwarroom.repository.TripPollOptionRepository;
import com.tripwarroom.repository.TripPollRepository;
import com.tripwarroom.repository.TripPollVoteRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TripPollService {

    private final TripPollRepository pollRepository;
    private final TripPollOptionRepository optionRepository;
    private final TripPollVoteRepository voteRepository;
    private final TripRoomMemberRepository memberRepository;
    private final TripRoomRepository roomRepository;

    public TripPollService(
            TripPollRepository pollRepository,
            TripPollOptionRepository optionRepository,
            TripPollVoteRepository voteRepository,
            TripRoomMemberRepository memberRepository,
            TripRoomRepository roomRepository) {

        this.pollRepository = pollRepository;
        this.optionRepository = optionRepository;
        this.voteRepository = voteRepository;
        this.memberRepository = memberRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Mono<TripPoll> createPoll(
            Long roomId,
            Long userId,
            CreatePollRequest request) {

        return requireEditor(roomId, userId)
                .then(Mono.defer(() -> {

                    TripPoll poll = new TripPoll();
                    poll.setRoomId(roomId);
                    poll.setQuestion(request.getQuestion().trim());
                    poll.setCreatedBy(userId);
                    poll.setStatus("OPEN");
                    poll.setCreatedAt(LocalDateTime.now());

                    return pollRepository.save(poll);
                }))
                .flatMap(savedPoll -> {

                    List<TripPollOption> options = request.getOptions()
                            .stream()
                            .map(optionText -> {
                                TripPollOption option = new TripPollOption();
                                option.setPollId(savedPoll.getId());
                                option.setOptionText(optionText.trim());
                                return option;
                            })
                            .toList();

                    return optionRepository.saveAll(options)
                            .then(Mono.just(savedPoll));
                });
    }

    public Mono<TripPoll> getPoll(
            Long roomId, Long pollId, Long userId) {

        return requireMember(roomId, userId)
                .then(pollRepository.findById(pollId)
                        .filter(poll -> poll.getRoomId().equals(roomId))
                        .switchIfEmpty(Mono.error(
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Poll not found"))));
    }

    public Flux<TripPoll> getRoomPolls(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .thenMany(
                        pollRepository.findByRoomIdOrderByCreatedAtDesc(roomId));
    }

    @Transactional
    public Mono<TripPollVote> castVote(
            Long roomId,
            Long pollId,
            Long userId,
            Long optionId) {

        return requireMember(roomId, userId)
                .then(findPoll(roomId, pollId))
                .flatMap(poll -> {

                    if (!"OPEN".equals(poll.getStatus())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Poll is closed"));
                    }

                    return voteRepository.existsByPollIdAndUserId(
                            pollId, userId)
                            .flatMap(alreadyVoted -> {

                                if (alreadyVoted) {
                                    return Mono.error(
                                            new ResponseStatusException(
                                                    HttpStatus.CONFLICT,
                                                    "You have already voted"));
                                }

                                return optionRepository.findById(optionId)
                                        .filter(option ->
                                                option.getPollId().equals(pollId))
                                        .switchIfEmpty(Mono.error(
                                                new ResponseStatusException(
                                                        HttpStatus.BAD_REQUEST,
                                                        "Invalid poll option")))
                                        .flatMap(option -> {

                                            TripPollVote vote =
                                                    new TripPollVote();

                                            vote.setPollId(pollId);
                                            vote.setOptionId(optionId);
                                            vote.setUserId(userId);
                                            vote.setVotedAt(
                                                    LocalDateTime.now());

                                            return voteRepository.save(vote);
                                        });
                            });
                });
    }

    public Mono<List<PollResult>> getPollResults(
            Long roomId,
            Long pollId,
            Long userId) {

        return requireMember(roomId, userId)
                .then(findPoll(roomId, pollId))
                .flatMap(poll ->
                        optionRepository.findByPollId(pollId)
                                .flatMap(option ->
                                        voteRepository
                                                .countByPollIdAndOptionId(
                                                        pollId, option.getId())
                                                .map(count ->
                                                        new PollResult(
                                                                option.getId(),
                                                                option.getOptionText(),
                                                                count)))
                                .collectList());
    }

    @Transactional
    public Mono<TripPoll> closePoll(
            Long roomId,
            Long pollId,
            Long userId) {

        return requireLeader(roomId, userId)
                .then(findPoll(roomId, pollId))
                .flatMap(poll -> {

                    poll.setStatus("CLOSED");
                    return pollRepository.save(poll);
                });
    }

    private Mono<TripPoll> findPoll(
            Long roomId, Long pollId) {

        return pollRepository.findById(pollId)
                .filter(poll -> poll.getRoomId().equals(roomId))
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Poll not found")));
    }

    private Mono<Void> requireMember(
            Long roomId, Long userId) {

        return roomRepository.existsById(roomId)
                .flatMap(exists -> {

                    if (!exists) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Trip room not found"));
                    }

                    return memberRepository.findByRoomIdAndUserId(
                            roomId, userId)
                            .switchIfEmpty(Mono.error(
                                    new ResponseStatusException(
                                            HttpStatus.FORBIDDEN,
                                            "You are not a member of this room")))
                            .then();
                });
    }

    private Mono<Void> requireEditor(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .then(memberRepository.findByRoomIdAndUserId(
                        roomId, userId))
                .flatMap(member -> {

                    if (!"LEADER".equals(member.getRole())
                            && !"PLANNER".equals(member.getRole())) {

                        return Mono.error(new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Only leaders and planners can create polls"));
                    }

                    return Mono.empty();
                });
    }

    private Mono<Void> requireLeader(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .then(memberRepository.findByRoomIdAndUserId(
                        roomId, userId))
                .flatMap(member -> {

                    if (!"LEADER".equals(member.getRole())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Only the room leader can close polls"));
                    }

                    return Mono.empty();
                });
    }

    public record PollResult(
            Long optionId,
            String optionText,
            Long voteCount) {
    }
}
