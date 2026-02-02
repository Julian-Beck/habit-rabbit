package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity representing a habit category in the database.
 * Categories are used to organize habits (e.g. "Health", "Work") and are
 * owned by specific users.
 */
@Getter
@Setter
@Entity
@Table(name="categories")
public class CategoryEntity {
    @Id
    @Column(name = "category_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /**
     * The owner of this category.
     * Managed via a Lazy-Fetch relationship to optimize performance.
     * {@link JsonBackReference} prevents infinite recursion during JSON serialization.
     */
    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    /**
     * Default constructor required by JPA.
     */
    public CategoryEntity() {}

    /**
     * Minimal constructor to create a category reference by ID.
     *
     * @param id the unique identifier of the category
     */
    public CategoryEntity(Long id) {
        this.id = id;
    }

    /**
     * Helper constructor for creating a new category with a specific owner.
     *
     * @param name   the name of the category
     * @param userId the ID of the user who owns this category
     */
    public CategoryEntity(String name, Long userId) {
        this.name = name;
        this.user = new UserEntity(userId);
    }
}
