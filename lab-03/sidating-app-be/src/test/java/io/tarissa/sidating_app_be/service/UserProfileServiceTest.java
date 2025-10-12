package io.tarissa.sidating_app_be.service;

import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileServiceImpl service;

    private Validator validator;
    private UserProfile user1, user2;
    private UUID user1Id, user2Id;

    @BeforeEach
    void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @BeforeEach
    void setUp() {
        user1Id = UUID.randomUUID();
        user2Id = UUID.randomUUID();

        user1 = UserProfile.builder()
                .id(user1Id)
                .name("Alice")
                .nickname("Ali")
                .email("alice@example.com")
                .phoneNumber("0811111111")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        user2 = UserProfile.builder()
                .id(user2Id)
                .name("Bob")
                .nickname("Bobby")
                .email("bob@example.com")
                .phoneNumber("0822222222")
                .gender("FEMALE")
                .birthdate(LocalDate.of(1990, 6, 15))
                .build();
    }

    @Test
    void testCreateAndGetUserProfile() {
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(i -> i.getArgument(0));
        CreateUserDto dto = CreateUserDto.builder()
                .name("Alice")
                .nickname("Ali")
                .email("alice@example.com")
                .phoneNumber("0811111111")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        UserProfile createdUser = service.createUserProfile(dto);

        assertNotNull(createdUser);
        assertTrue(createdUser.isActive(), "Newly created users should be active by default");
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfile() {
        UUID userId = UUID.randomUUID();
        UserProfile userProfile = UserProfile.builder()
                .id(userId)
                .name("A")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        UpdateUserDto updateDto = UpdateUserDto.builder()
                .id(userId)
                .name("Updated")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        when(userProfileRepository.findByIdAndDeletedAtIsNull(userId)).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserProfile updatedUser = service.updateUserProfile(updateDto);

        assertNotNull(updatedUser);
        assertEquals("Updated", updatedUser.getName());

        verify(userProfileRepository, times(1)).findByIdAndDeletedAtIsNull(userId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfile_NotFoundReturnsNull() {
        UUID missingId = UUID.randomUUID();
        when(userProfileRepository.findByIdAndDeletedAtIsNull(missingId)).thenReturn(Optional.empty());
        UpdateUserDto dto = UpdateUserDto.builder().id(missingId).name("X").build();
        assertNull(service.updateUserProfile(dto));
    }

    @Test
    void testSoftDeleteUserProfile_SetsDeletedAtAndSaves() {
        when(userProfileRepository.findByIdAndDeletedAtIsNull(user1Id)).thenReturn(Optional.of(user1));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(i -> i.getArgument(0));

        UserProfile deleted = service.deleteUserProfile(user1Id);

        assertNotNull(deleted);
        assertNotNull(deleted.getDeletedAt(), "deletedAt should be set for soft delete");
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfile_NotFoundReturnsNull() {
        UUID missingId = UUID.randomUUID();
        when(userProfileRepository.findByIdAndDeletedAtIsNull(missingId)).thenReturn(Optional.empty());
        assertNull(service.deleteUserProfile(missingId));
    }

    @Test
    void testValidation_CreateUserDto_InvalidEmail() {
        CreateUserDto dto = CreateUserDto.builder()
                .name("A")
                .nickname("N")
                .email("invalid-email")
                .phoneNumber("0811111111")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();
        Set<ConstraintViolation<CreateUserDto>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void testValidation_UpdateUserDto_MissingId() {
        UpdateUserDto dto = UpdateUserDto.builder()
                .name("A")
                .nickname("N")
                .email("a@example.com")
                .phoneNumber("0811111111")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();
        Set<ConstraintViolation<UpdateUserDto>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id")));
    }

    @Test
    void testReadUserProfileDto_AgeAndGroupMapping() {
        when(userProfileRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(user2));
        List<ReadUserProfileDto> dtos = service.getAllUserProfilesAsDto();
        assertEquals(1, dtos.size());
        ReadUserProfileDto dto = dtos.get(0);
        assertEquals("Bob", dto.getName());
        assertTrue(dto.getAge() >= 0);
        assertNotNull(dto.getAgeGroup());
    }

    @Test
    void testSearchUserProfilesByName_ContainsIgnoreCase() {
        when(userProfileRepository.findAllByDeletedAtIsNullAndNameContainingIgnoreCase(any(String.class)))
                .thenReturn(Arrays.asList(user1));
        List<ReadUserProfileDto> results = service.searchUserProfilesByName("  Al  ");
        assertEquals(1, results.size());
        assertEquals("Alice", results.get(0).getName());
    }

    @Test
    void testSearchUserProfilesByName_EmptyFallsBackToAll() {
        when(userProfileRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(user1, user2));
        List<ReadUserProfileDto> results = service.searchUserProfilesByName("   ");
        assertEquals(2, results.size());
    }

    @Test
    void testGetUserProfileAsDto_NotFoundReturnsNull() {
        UUID missingId = UUID.randomUUID();
        when(userProfileRepository.findByIdAndDeletedAtIsNull(missingId)).thenReturn(Optional.empty());
        assertNull(service.getUserProfileAsDto(missingId));
    }

    @Test
    void testCalculateLoveMatchScore_SameGender_InRange0to49() {
        for (int i = 0; i < 20; i++) {
            int score = service.calculateLoveMatchScore("MALE", "MALE");
            assertTrue(score >= 0 && score < 50);
        }
    }

    @Test
    void testCalculateLoveMatchScore_DifferentGender_InRange50to100() {
        for (int i = 0; i < 20; i++) {
            int score = service.calculateLoveMatchScore("MALE", "FEMALE");
            assertTrue(score >= 50 && score <= 100);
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
