package org.example.habitrabbit.Entities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class UserEntityTests {

    private UserEntity user;

    @BeforeEach
    public void setUp() {
        //vor jedem test neues Objet erstellt --> Tests sind unan#bhängig voneinander
        user = new UserEntity();
    }

    @Test
    public void testBasicUser_StandardImplementation() {
        //name und passtwort richtig gespeichert

        user.setName("Ronaldo");
        user.setPasswordHash("Ronaldo123");

        assertEquals("Ronaldo", user.getName(),"Name sollte Ronaldo sein");
        assertEquals("Ronaldo123", user.getPasswordHash(),"Password sollte Ronaldo123 sein");
    }

    @Test
    public void testBasicStreakLogic() {
        //streak zähler richtig gesetzt
        user.setLoginStreak(2);

        assertTrue(user.getLoginStreak() > 0,"Login streak positive Zahl sein");
        assertFalse(user.getLoginStreak() < 0,"Login streak sollte keine negative Zahl sein");
        assertEquals(2,user.getLoginStreak(),"Login streak sollte genau 2 sein");
    }

    @Test
    public void testIfDateNotSet() {

        assertNull(user.getLastLoginDate(),"Am Anfang sollte Datum null sein");

        LocalDate today = LocalDate.now();
        user.setLastLoginDate(today);

        assertNotNull(user.getLastLoginDate(),"Last login date is set and not null");
        assertEquals(today,user.getLastLoginDate(),"Last login date is today");
    }

    @Test
    public void testID() {
        user.setId(123L);
        assertEquals(123L,user.getId(),"Id sollte 123L sein");
    }

}
