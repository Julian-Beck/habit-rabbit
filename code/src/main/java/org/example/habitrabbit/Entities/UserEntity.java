package org.example.habitrabbit.Entities;

import jakarta.persistence.*;

import java.util.Set;

@Entity
@Table(name = "user")
public class UserEntity {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Id
    private Long id;


    private String name;
    private String passwordHash;
    private String description;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<HabitEntity> habits;

}
