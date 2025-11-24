package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private String passwordHash;

    @Getter
    @Setter
    private String description;


    @Getter
    @Setter
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<HabitEntity> habits = new HashSet<>();


    @Getter
    @Setter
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
