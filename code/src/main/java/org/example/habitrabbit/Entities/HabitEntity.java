package org.example.habitrabbit.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.habitrabbit.DTOs.HabitDTO;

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

    @Getter
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    @Getter
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    public HabitEntity() { }

    public HabitEntity(String name, String description, CategoryEntity category, UserEntity user) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.user = user;
    }

//    @Override
//    public String toString() {
//        return String.format("{\n \"id\": %s,\n " +
//                        "\"name\": \"%s\",\n " +
//                        "\"password\": \"%s\",\n " +
//                        "\"description\": \"%s\"," +
//                        "\"userId\": \"%s\"," +
//                        "\"categoryId\": \"%s\"," +
//                        "\n}",
//                this.id,
//                this.name,
//                this.description,
//                this.user != null ? getId() : "-",
//                this.category != null ? getId() : "-");
//    }

    private HabitDTO mapToHabitDTO(HabitEntity entity) {
        HabitDTO dto = new HabitDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        //dto.setCategory(entity.getCategory().getId());
        return dto;
    }
}
