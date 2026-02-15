package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * JPA entity representing a completion entry of a habit.
 *
 * <p>
 * Each tracker entry indicates that a specific habit was completed
 * by a user on a given date. Tracker entries are used to calculate
 * statistics such as streaks and total completion counts.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "trackers")
public class TrackerEntity {

    /**
     * Primary key of the tracking entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Long id;

    /**
     * Date on which the habit was completed.
     *
     * <p>
     * Stored as a {@link LocalDate}. Despite the column name {@code timestamp},
     * this field represents a calendar date only (no time component).
     * </p>
     */
    @Column(name = "timestamp", nullable = false)
    private LocalDate completingDate;

    /**
     * Habit associated with this completion entry.
     *
     * <p>
     * Defined as a many-to-one relationship.
     * {@link JsonBackReference} prevents circular JSON serialization
     * in the bidirectional habit-tracker relationship.
     * </p>
     */
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "habit_id")
    private HabitEntity habit;

    /**
     * User who completed the habit.
     *
     * <p>
     * This additional reference (the habit already references the user)
     * allows efficient queries for user-based statistics without requiring
     * joins through the habit entity.
     * </p>
     */
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
