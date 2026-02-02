package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Persistence entity representing a completion record of a habit.
 * Each entry in the 'trackers' table signifies that a specific habit
 * was successfully performed by a user on a given date.
 */
@Getter
@Setter
@Entity
@Table(name = "trackers")
public class TrackerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Long id;


    @Column(name = "timestamp",nullable = false)
    private LocalDate completingDate;

    /**
     * The habit associated with this completion record.
     * {@link JsonBackReference} prevents infinite loops when serializing habits.
     */
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name ="habit_id")
    private HabitEntity habit;

    /**
     * The user who performed the habit.
     * This redundant link (habit already knows the user) allows for
     * faster queries when calculating total statistics for a user.
     */
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name ="user_id", nullable = false)
    private UserEntity user;
}
