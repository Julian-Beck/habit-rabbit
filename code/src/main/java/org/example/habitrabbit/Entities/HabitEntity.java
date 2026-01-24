package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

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

    @Enumerated(EnumType.STRING)
    //default wert = daily
    private FrequencyOfHabit frequency = FrequencyOfHabit.DAILY;

    //für habits bis bestimmten datum
    private LocalDate dueTilDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @JsonManagedReference
    @OneToMany(mappedBy = "habit")
    private List<TrackerEntity> trackers;

    // trennung von db und frontend --> durch transient nicht in db gespeichert temporär
    @Transient
    private boolean doneForToday;

    public HabitEntity() { }

    public HabitEntity(String name, String description, CategoryEntity category, UserEntity user) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.user = user;
        //freuquencyOfHabit hinzufügen falls wir später auswählbar machen
    }

}
