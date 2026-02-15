package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a habit.
 *
 * <p>
 * Stores the core configuration of a habit, its category, owner,
 * recurrence frequency and its tracking history.
 * </p>
 */
@Entity
@Table(name = "habits")
@Getter
@Setter
public abstract class HabitEntity {

    /**
     * Primary key of the habit.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Display name of the habit.
     */
    private String name;

    /**
     * Optional description providing additional details about the habit.
     */
    private String description;

    /**
     * Category this habit belongs to.
     *
     * <p>
     * Defined as a many-to-one relationship with eager fetching
     * to allow immediate access to category data.
     * </p>
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    /**
     * Owning user of this habit.
     *
     * <p>
     * {@link JsonBackReference} prevents circular JSON serialization
     * in the bidirectional user-habit relationship.
     * </p>
     */
    @JsonBackReference
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    /**
     * Tracking history of this habit.
     *
     * <p>
     * Represents completion entries linked to this habit.
     * {@link JsonManagedReference} allows serialization of the tracker list.
     * </p>
     */
    @JsonManagedReference
    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL)
    private List<TrackerEntity> trackers = new ArrayList<>();


    /**
     * Default constructor for JPA.
     */
    public HabitEntity() { }

    /**
     * Creates a new habit with essential properties.
     *
     * @param name      the habit's name
     * @param category  the assigned category
     * @param user      the owning user
     */
    public HabitEntity(String name, CategoryEntity category, UserEntity user) {
        this.name = name;
        this.category = category;
        this.user = user;
    }

    public abstract boolean isDone();
    public abstract FrequencyOfHabit getType();
}
