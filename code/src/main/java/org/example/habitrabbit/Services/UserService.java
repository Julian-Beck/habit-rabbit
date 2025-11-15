package org.example.habitrabbit.Services;

// helper function (not necessary)
public class UserService {
    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    public UserService(UserRepository userRepository, HabitRepository habitRepository){
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    public List<HabitDTO> getAllHabits(Long userId){
        List<HabitEntity> habits = habitRepository.findByUser_Id(userId);

        return habits.stream()
                .map(this::mapToHabitsDTO)
                .filter(Objects::nonNUll)
                .collect(Collectors.toSet)
    }

    private HabitDTO mapToHabitDTO(HabitEntity entity){
        HabitDTO dto =new HabitDTO();
        dto.setId(entity.getHabitId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCategory(entity.getCategory());
        return dto;
    }
}
