package io.tarissa.sidating_app_be.service;

import io.tarissa.sidating_app_be.model.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserProfileServiceTest {
    private UserProfileServiceImpl service;
    private UserProfile user1, user2, notExist, userNullId;

    @BeforeEach
    void setUp() {
        service = new UserProfileServiceImpl();

        user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("A")
                .gender("MALE")
                .birthdate(LocalDate.of(2000,1,1))
                .build();

        user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("B")
                .gender("FEMALE")
                .birthdate(LocalDate.of(2001,2,2))
                .build();

        notExist = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Ghost")
                .gender("MALE")
                .birthdate(LocalDate.of(1990,1,1))
                .build();
                
        userNullId = UserProfile.builder()
                .id(null)
                .name("NullId")
                .gender("MALE")
                .birthdate(LocalDate.of(1990,1,1))
                .build();
    }

    @Test
    void testCreateAndGetUserProfile() {
        service.createUserProfile(user1);
        service.createUserProfile(user2);
        assertEquals(2, service.getAllUserProfiles().size());
        assertEquals(user1.getName(), service.getUserProfile(user1.getId()).getName());
    }

    @Test
    void testUpdateUserProfile() {
        service.createUserProfile(user1);
        user1.setName("Updated");
        UserProfile updated = service.updateUserProfile(user1);
        assertNotNull(updated);
        assertEquals("Updated", updated.getName());
        assertNull(service.updateUserProfile(notExist));
        assertNull(service.updateUserProfile(userNullId));
    }

    @Test
    void testDeleteUserProfile() {
        service.createUserProfile(user1);
        UserProfile deleted = service.deleteUserProfile(user1.getId());
        assertNotNull(deleted);
        assertNull(service.getUserProfile(user1.getId()));
        assertNull(service.deleteUserProfile(UUID.randomUUID()));
        assertNull(service.deleteUserProfile(null));
    }

    @Test
    void testCalculateLoveMatchScore_SameGender_InRange0to49() {
        for (int i = 0; i < 100; i++) {
            int score = service.calculateLoveMatchScore("MALE", "MALE");
            assertTrue(score >= 0 && score < 50, "Expected 0 <= score < 50 but got " + score);
        }
    }

    @Test
    void testCalculateLoveMatchScore_DifferentGender_InRange50to100() {
        for (int i = 0; i < 100; i++) {
            int score = service.calculateLoveMatchScore("MALE", "FEMALE");
            assertTrue(score >= 50 && score <= 100, "Expected 50 <= score <= 100 but got " + score);
        }
    }

    @Test
    void testCalculateLoveMatchScore_NullAndWhitespaceHandled() {
        int score1 = service.calculateLoveMatchScore(null, " ");
        int score2 = service.calculateLoveMatchScore("FEMALE", null);
        assertTrue(score1 >= 50 && score1 <= 100);
        assertTrue(score2 >= 50 && score2 <= 100);
    }
}