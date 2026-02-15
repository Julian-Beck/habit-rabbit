package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA entity representing a habit category.
 *
 * <p>
 * Categories are used to organize habits (e.g. "Health", "Work").
 * Each category is owned by exactly one {@link UserEntity}.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "categories")
public class CategoryEntity {

    /**
     * Primary key of the category.
     */
    @Id
    @Column(name = "category_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the category.
     */
    private String name;

    /**
     * Owning user of this category.
     *
     * <p>
     * Defined as a many-to-one relationship with lazy fetching.
     * {@link JsonBackReference} prevents infinite recursion during JSON serialization
     * in bidirectional relationships.
     * </p>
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
     * Creates a category reference using only its identifier.
     *
     * @param id the unique identifier of the category
     */
    public CategoryEntity(Long id) {
        this.id = id;
    }

    /**
     * Creates a new category and assigns it to a user by id.
     *
     * <p>
     * Internally creates a lightweight {@link UserEntity} reference
     * using the provided user id (no database lookup is performed).
     * </p>
     *
     * @param name   the name of the category
     * @param userId the id of the owning user
     */
    public CategoryEntity(String name, Long userId) {
        this.name = name;
        this.user = new UserEntity(userId);
    }
}
