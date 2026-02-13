package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

/**
 * Persistence entity representing a habit.
 * This entity stores the core configuration of a habit, its categorization,
 * ownership, and a history of its completions (trackers).
 */
@Entity
@Table(name = "habits")
@Getter
@Setter
public class HabitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    private String name;

    private String description;

    /**
     * Defines how often the habit should be performed.
     * Stored as a string in the database. Defaults to DAILY.
     */
    @Enumerated(EnumType.STRING)
    private FrequencyOfHabit frequency = FrequencyOfHabit.DAILY;

    private LocalDate dueTilDate;

    /**
     * The category this habit belongs to.
     * Uses EAGER fetching to ensure category details are available for display.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    /**
     * The owner of the habit.
     * {@link JsonBackReference} prevents circular dependencies in the user-habit relationship.
     */
    @JsonBackReference
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    /**
     * List of completion entries for this habit.
     * {@link JsonManagedReference} allows serializing the tracking history.
     */
    @JsonManagedReference
    @OneToMany(mappedBy = "habit")
    private List<TrackerEntity> trackers;

    /**
     * Transient flag indicating if the habit has been completed by the user today.
     * This field is computed at runtime and not persisted in the database.
     */
    @Transient
    private boolean doneForToday;

    /**
     * Default constructor for JPA.
     */
    public HabitEntity() { }

    /**
     * Creates a new habit with essential fields.
     *
     * @param name        the habit's title
     * @param description the habit's description
     * @param category    the assigned category
     * @param user        the owning user
     */
    public HabitEntity(String name, String description, CategoryEntity category, UserEntity user) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.user = user;
        //freuquencyOfHabit hinzufügen falls wir später auswählbar machen
    }

}
