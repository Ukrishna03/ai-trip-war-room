package com.tripwarroom.analytics.repository;

import java.math.BigDecimal;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import com.tripwarroom.analytics.dto.MemberContributionResponse;
import com.tripwarroom.analytics.dto.TripAnalyticsResponse;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class TripAnalyticsRepository {

    private final DatabaseClient databaseClient;

    public TripAnalyticsRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<TripAnalyticsResponse> getRoomOverview(Long roomId) {

        String sql = """
                SELECT
                    (SELECT COUNT(*)
                     FROM trip_room_members
                     WHERE room_id = :roomId) AS member_count,

                    (SELECT COUNT(*)
                     FROM itinerary_activities
                     WHERE room_id = :roomId) AS activity_count,

                    (SELECT COUNT(*)
                     FROM chat_messages
                     WHERE room_id = :roomId) AS message_count,

                    (SELECT COUNT(*)
                     FROM trip_polls
                     WHERE room_id = :roomId) AS poll_count,

                    (SELECT COUNT(*)
                     FROM trip_poll_votes v
                     JOIN trip_polls p ON p.id = v.poll_id
                     WHERE p.room_id = :roomId) AS vote_count,

                    COALESCE(
                        (SELECT total_budget
                         FROM trip_budgets
                         WHERE room_id = :roomId),
                        0
                    ) AS total_budget,

                    COALESCE(
                        (SELECT SUM(amount)
                         FROM trip_expenses
                         WHERE room_id = :roomId),
                        0
                    ) AS total_spent,

                    COALESCE(
                        (SELECT currency
                         FROM trip_budgets
                         WHERE room_id = :roomId),
                        'INR'
                    ) AS currency
                """;

        return databaseClient.sql(sql)
                .bind("roomId", roomId)
                .map((row, metadata) -> {

                    Long members = row.get("member_count", Long.class);
                    Long activities = row.get("activity_count", Long.class);
                    Long messages = row.get("message_count", Long.class);
                    Long polls = row.get("poll_count", Long.class);
                    Long votes = row.get("vote_count", Long.class);

                    BigDecimal budget =
                            row.get("total_budget", BigDecimal.class);

                    BigDecimal spent =
                            row.get("total_spent", BigDecimal.class);

                    String currency =
                            row.get("currency", String.class);

                    return new TripAnalyticsResponse(
                            roomId,
                            members,
                            activities,
                            messages,
                            polls,
                            votes,
                            budget,
                            spent,
                            budget.subtract(spent),
                            currency
                    );
                })
                .one();
    }

    public Flux<MemberContributionResponse> getMemberContributions(
            Long roomId) {

        String sql = """
                SELECT
                    m.user_id,
                    u.full_name,
                    m.role,

                    (SELECT COUNT(*)
                     FROM itinerary_activities a
                     WHERE a.room_id = m.room_id
                       AND a.created_by = m.user_id)
                       AS activities_created,

                    (SELECT COUNT(*)
                     FROM chat_messages c
                     WHERE c.room_id = m.room_id
                       AND c.sender_id = m.user_id)
                       AS messages_sent,

                    (SELECT COUNT(*)
                     FROM trip_poll_votes v
                     JOIN trip_polls p ON p.id = v.poll_id
                     WHERE p.room_id = m.room_id
                       AND v.user_id = m.user_id)
                       AS votes_cast,

                    COALESCE(
                        (SELECT SUM(e.amount)
                         FROM trip_expenses e
                         WHERE e.room_id = m.room_id
                           AND e.paid_by = m.user_id),
                        0
                    ) AS expenses_paid

                FROM trip_room_members m
                JOIN app_users u ON u.id = m.user_id
                WHERE m.room_id = :roomId
                ORDER BY u.full_name
                """;

        return databaseClient.sql(sql)
                .bind("roomId", roomId)
                .map((row, metadata) ->
                        new MemberContributionResponse(
                                row.get("user_id", Long.class),
                                row.get("full_name", String.class),
                                row.get("role", String.class),
                                row.get("activities_created", Long.class),
                                row.get("messages_sent", Long.class),
                                row.get("votes_cast", Long.class),
                                row.get("expenses_paid", BigDecimal.class)
                        ))
                .all();
    }
}
