package org.example.habitrabbit.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "trackers")
public class TrackerEntity {
    @Id //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Long id;


    @Column(name = "timestamp",nullable = false)
    private LocalDate completingDate;

    @JsonBackReference
    @ManyToOne //Foreign key
    @JoinColumn(name ="habit_id")
    private HabitEntity habit;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name ="user_id", nullable = false)
    private UserEntity user;
}
