package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * JPA entity representing a user within HabitRabbit.
 *
 * <p>
 * Stores authentication data (hashed password) and basic progress-related state
 * such as login streak and last login date. A user owns habits and categories.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "users")
public class UserEntity {

    /**
     * Primary key of the user.
     */
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Display name / username of the user.
     */
    private String name;

    /**
     * Hashed password (never store plaintext passwords).
     */
    private String passwordHash;

    /**
     * Current login streak count (number of consecutive days).
     */
    @Column(nullable = false)
    private int loginStreak = 0;

    /**
     * Date of the last login used to calculate the login streak.
     */
    private LocalDate lastLoginDate;

    /**
     * Habits owned by the user.
     *
     * <p>
     * {@link JsonManagedReference} marks the parent side of the relationship
     * for JSON serialization in a bidirectional mapping.
     * </p>
     */
    @JsonManagedReference("user-habits")
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<HabitEntity> habits = new HashSet<>();

    /**
     * Categories created/owned by the user.
     *
     * <p>
     * Stored as a {@link Set} to prevent duplicates in memory.
     * {@link JsonManagedReference} marks the parent side of the relationship
     * for JSON serialization in a bidirectional mapping.
     * </p>
     */
    @JsonManagedReference("user-categories")
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<CategoryEntity> categories = new HashSet<>();

    /**
     * Default constructor required by JPA.
     */
    public UserEntity() {
    }

    /**
     * Creates a lightweight user reference using only its identifier.
     *
     * <p>
     * Useful for setting relations without loading the full entity from the database.
     * </p>
     *
     * @param id the unique identifier of the user
     */
    public UserEntity(Long id) {
        this.id = id;
    }

    /**
     * Calculates the total number of completion entries across all habits owned by this user.
     *
     * <p>
     * This is a derived value based on the currently loaded {@link #habits} and their tracker collections.
     * </p>
     *
     * @return total number of trackers associated with the user's habits
     */
    public long getTrackerCount() {
        long count = 0;
        for (HabitEntity habit : habits) {
            count += habit.getTrackers().size();
        }
        return count;
    }
}
