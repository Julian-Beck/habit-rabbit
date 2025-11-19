package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "trackers")
public class TrackerEntity {
    @Id //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    @Getter
    @Setter
    private Long id;


    @Column(name = "timestamp",nullable = false)
    @Getter
    @Setter
    private LocalDate completingDate;

    @ManyToOne //Foreign key
    @JoinColumn(name ="habit_id")
    @Getter
    @Setter
    private HabitEntity habit;







}
