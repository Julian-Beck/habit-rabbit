package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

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

    private String description;

    // daily streak (ronaldo)
    @Column(nullable = false)
    private int loginStreak = 0;


    //  last day app opened
    private LocalDate lastLoginDate;

    @JsonManagedReference("user-habits")
    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
    private Set<HabitEntity> habits = new HashSet<>();

    @JsonManagedReference("user-categories")
    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
    private Set<CategoryEntity> categories = new HashSet<>();

    public UserEntity() {
    }

    public UserEntity(Long id) {
        this.id = id;
    }

    public long getTrackerCount() {
        long count = 0;
        for (HabitEntity habit : habits) {
            count += habit.getTrackers().size();
        }
        return count;
    }
}