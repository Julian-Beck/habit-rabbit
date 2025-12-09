package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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

    @JsonManagedReference
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<HabitEntity> habits = new HashSet<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<CategoryEntity> categories = new HashSet<>();

    public UserEntity() {}

    public UserEntity(Long id) {
        this.id = id;
    }

//    @Override
//    public String toString() {
//        return String.format("{\n \"id\": %s,\n " +
//                "\"name\": \"%s\",\n " +
//                "\"password\": \"%s\",\n " +
//                "\"description\": \"%s\"\n}",
//                this.id,
//                this.name,
//                this.passwordHash,
//                this.description);
//    }
}
