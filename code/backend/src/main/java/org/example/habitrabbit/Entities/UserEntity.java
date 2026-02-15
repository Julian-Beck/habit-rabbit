package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Persistence entity representing a user within HabitRabbit.
 * This class manages user credentials, profile information, and core gamification
 * metrics such as login streaks and total progress tracking.
 */
@Getter
@Setter
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String passwordHash;

    @Column(nullable = false)
    private int loginStreak = 0;

    private LocalDate lastLoginDate;

    /**
     * Collection of habits owned by the user.
     * Uses EAGER fetching to ensure full profile availability.
     * {@link JsonManagedReference} handles the parent side of the relationship.
     */
    @JsonManagedReference("user-habits")
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<HabitEntity> habits = new HashSet<>();

    /**
     * Collection of custom categories created by the user.
     * Managed as a Set to prevent duplicate category entries.
     */
    @JsonManagedReference("user-categories")
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<CategoryEntity> categories = new HashSet<>();

    /**
     * Default constructor required for JPA persistence.
     */
    public UserEntity() {
    }

    /**
     * Constructor for creating a reference to a user by ID.
     * Useful for setting relations without loading the full profile.
     *
     * @param id the unique identifier of the user
     */
    public UserEntity(Long id) {
        this.id = id;
    }

    /**
     * Calculates the total number of habit completions across all habits owned by the user.
     * This derived metric is used to determine the user's overall level.
     *
     * @return the total count of all trackers associated with this user's habits
     */
    public long getTrackerCount() {
        long count = 0;
        for (HabitEntity habit : habits) {
            count += habit.getTrackers().size();
        }
        return count;
    }
}