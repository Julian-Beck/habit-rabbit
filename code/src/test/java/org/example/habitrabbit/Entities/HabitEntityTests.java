package org.example.habitrabbit.Entities;

import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HabitEntityTests {

    private HabitEntity habit;

    @BeforeEach
    public void setup() {
        habit = new HabitEntity();

    }

    @Test
    public void testBasicHabit_StandartImplementation() {
        //name und description prüfen

        habit.setName("Laufen");
        habit.setDescription("Jeden Abend 30min");

        assertEquals("Laufen", habit.getName(), "Der Habitname sollte Laufen sein");
        assertEquals("Jeden Abend 30min", habit.getDescription(), "Die Beschreibung sollte Jeden Abend 30min sein");
    }

    @Test
    public void testFrequencyEnum() {
        habit.setFrequency(FrequencyOfHabit.DAILY);

        assertEquals(FrequencyOfHabit.DAILY, habit.getFrequency());
        assertNotEquals(FrequencyOfHabit.WEEKLY, habit.getFrequency());
    }

    @Test
    public void testUserRelationSimplified() {
        UserEntity user = new UserEntity();
        user.setName("Emma");

        habit.setUser(user);

        assertNotNull(habit.getUser());
        assertEquals("Emma", habit.getUser().getName());
    }

    @Test
    public void testIdAssignment(){
        habit.setId(234L);
        assertEquals(234L, habit.getId());
    }
}
