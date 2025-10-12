package io.tarissa.sidating_app_be.restservice;

import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;
import io.tarissa.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileRestServiceImpl userProfileRestService;

    private UUID testId;
    private UserProfile testUserProfile;
    private AddUserProfileRequestDTO addRequestDTO;
    private UpdateUserProfileRequestDTO updateRequestDTO;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        // Sample UserProfile for testing
        testUserProfile = UserProfile.builder()
                .id(testId)
                .name("John Doe")
                .nickname("Johnny")
                .birthdate(LocalDate.of(1995, 5, 15))
                .hobbies("Reading, Gaming")
                .gender("Male")
                .location("Jakarta")
                .bio("Test bio")
                .email("john@example.com")
                .phoneNumber("081234567890")
                .interests("Technology, Sports")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        // Sample AddUserProfileRequestDTO (no builder available)
        addRequestDTO = new AddUserProfileRequestDTO();
        addRequestDTO.setName("Jane Smith");
        addRequestDTO.setNickname("Janie");
        addRequestDTO.setBirthdate(LocalDate.of(1998, 8, 20));
        addRequestDTO.setHobbies(Arrays.asList("Cooking", "Traveling"));
        addRequestDTO.setGender("Female");
        addRequestDTO.setLocation("Bandung");
        addRequestDTO.setBio("Love to travel");
        addRequestDTO.setEmail("jane@example.com");
        addRequestDTO.setPhoneNumber("082345678901");
        addRequestDTO.setInterests(Arrays.asList("Food", "Adventure"));

        // Sample UpdateUserProfileRequestDTO (no builder available)
        updateRequestDTO = new UpdateUserProfileRequestDTO();
        updateRequestDTO.setId(testId);
        updateRequestDTO.setName("John Doe Updated");
        updateRequestDTO.setNickname("JD");
        updateRequestDTO.setBirthdate(LocalDate.of(1995, 5, 15));
        updateRequestDTO.setHobbies(Arrays.asList("Reading", "Swimming"));
        updateRequestDTO.setGender("Male");
        updateRequestDTO.setLocation("Surabaya");
        updateRequestDTO.setBio("Updated bio");
        updateRequestDTO.setEmail("john.updated@example.com");
        updateRequestDTO.setPhoneNumber("083456789012");
        updateRequestDTO.setInterests(Arrays.asList("Tech", "Fitness"));
        updateRequestDTO.setActive(true);
    }

    @Test
    void createUserProfile_Success() {
        // Arrange
        UserProfile savedProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(addRequestDTO.getName())
                .nickname(addRequestDTO.getNickname())
                .birthdate(addRequestDTO.getBirthdate())
                .hobbies("Cooking, Traveling")
                .gender(addRequestDTO.getGender())
                .location(addRequestDTO.getLocation())
                .bio(addRequestDTO.getBio())
                .email(addRequestDTO.getEmail())
                .phoneNumber(addRequestDTO.getPhoneNumber())
                .interests("Food, Adventure")
                .build();

        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(savedProfile);

        // Act
        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(addRequestDTO.getName(), result.getName());
        assertEquals(addRequestDTO.getNickname(), result.getNickname());
        assertEquals(addRequestDTO.getGender(), result.getGender());
        assertEquals(addRequestDTO.getLocation(), result.getLocation());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_WithEmptyHobbiesAndInterests() {
        // Arrange
        AddUserProfileRequestDTO emptyListsDTO = new AddUserProfileRequestDTO();
        emptyListsDTO.setName("Test User");
        emptyListsDTO.setNickname("TU");
        emptyListsDTO.setBirthdate(LocalDate.of(2000, 1, 1));
        emptyListsDTO.setHobbies(Collections.emptyList());
        emptyListsDTO.setGender("Male");
        emptyListsDTO.setLocation("Jakarta");
        emptyListsDTO.setBio("Test");
        emptyListsDTO.setEmail("test@example.com");
        emptyListsDTO.setPhoneNumber("081234567890");
        emptyListsDTO.setInterests(Collections.emptyList());

        UserProfile savedProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(emptyListsDTO.getName())
                .nickname(emptyListsDTO.getNickname())
                .birthdate(emptyListsDTO.getBirthdate())
                .hobbies(null)
                .gender(emptyListsDTO.getGender())
                .location(emptyListsDTO.getLocation())
                .bio(emptyListsDTO.getBio())
                .email(emptyListsDTO.getEmail())
                .phoneNumber(emptyListsDTO.getPhoneNumber())
                .interests(null)
                .build();

        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(savedProfile);

        // Act
        UserProfileResponseDTO result = userProfileRestService.createUserProfile(emptyListsDTO);

        // Assert
        assertNotNull(result);
        assertNull(result.getHobbies());
        assertNull(result.getInterests());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void getAllUserProfile_ReturnsProfiles() {
        // Arrange
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUserProfile.getName(), result.get(0).getName());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void getAllUserProfile_ReturnsEmptyList() {
        // Arrange
        when(userProfileRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void searchUserProfilesByName_WithValidName_ReturnsMatchingProfiles() {
        // Arrange
        String searchTerm = "John";
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findByNameContainingIgnoreCase(searchTerm)).thenReturn(profiles);

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName(searchTerm);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUserProfile.getName(), result.get(0).getName());
        verify(userProfileRepository, times(1)).findByNameContainingIgnoreCase(searchTerm);
        verify(userProfileRepository, never()).findAll();
    }

    @Test
    void searchUserProfilesByName_WithEmptyString_ReturnsAllProfiles() {
        // Arrange
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCase(any());
    }

    @Test
    void searchUserProfilesByName_WithNull_ReturnsAllProfiles() {
        // Arrange
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName(null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCase(any());
    }

    @Test
    void searchUserProfilesByName_WithWhitespace_ReturnsAllProfiles() {
        // Arrange
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        // Act
        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("   ");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void getUserProfile_Found_ReturnsProfile() {
        // Arrange
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(testUserProfile));

        // Act
        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testId);

        // Assert
        assertNotNull(result);
        assertEquals(testUserProfile.getId(), result.getId());
        assertEquals(testUserProfile.getName(), result.getName());
        assertEquals(testUserProfile.getEmail(), result.getEmail());
        verify(userProfileRepository, times(1)).findById(testId);
    }

    @Test
    void getUserProfile_NotFound_ReturnsNull() {
        // Arrange
        when(userProfileRepository.findById(testId)).thenReturn(Optional.empty());

        // Act
        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testId);

        // Assert
        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testId);
    }

    @Test
    void getUserProfile_CalculatesAgeCorrectly() {
        // Arrange
        LocalDate birthdate = LocalDate.now().minusYears(25);
        UserProfile profile = testUserProfile.toBuilder()
                .birthdate(birthdate)
                .build();
        
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(profile));

        // Act
        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testId);

        // Assert
        assertNotNull(result);
        assertEquals(25, result.getAge());
        assertEquals("18-25", result.getAgeGroup());
    }

    @Test
    void getUserProfile_CalculatesAgeGroups() {
        // Test age group 26-35
        testAgeGroup(30, "26-35");
        
        // Test age group 36-45
        testAgeGroup(40, "36-45");
        
        // Test age group 45+
        testAgeGroup(50, "45+");
        
        // Test under 18
        testAgeGroup(15, "Under 18");
    }

    private void testAgeGroup(int yearsAgo, String expectedAgeGroup) {
        LocalDate birthdate = LocalDate.now().minusYears(yearsAgo);
        UserProfile profile = testUserProfile.toBuilder()
                .birthdate(birthdate)
                .build();
        
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(profile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testId);

        assertNotNull(result);
        assertEquals(expectedAgeGroup, result.getAgeGroup());
        
        reset(userProfileRepository);
    }

    @Test
    void getUserProfile_WithNullBirthdate_ReturnsNullAge() {
        // Arrange
        UserProfile profile = testUserProfile.toBuilder()
                .birthdate(null)
                .build();
        
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(profile));

        // Act
        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testId);

        // Assert
        assertNotNull(result);
        assertNull(result.getAge());
        assertNull(result.getAgeGroup());
    }

    @Test
    void updateUserProfile_Success() {
        // Arrange
        UserProfile updatedProfile = testUserProfile.toBuilder()
                .name(updateRequestDTO.getName())
                .nickname(updateRequestDTO.getNickname())
                .hobbies("Reading, Swimming")
                .location(updateRequestDTO.getLocation())
                .bio(updateRequestDTO.getBio())
                .email(updateRequestDTO.getEmail())
                .phoneNumber(updateRequestDTO.getPhoneNumber())
                .interests("Tech, Fitness")
                .build();

        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(testUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(updatedProfile);

        // Act
        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updateRequestDTO.getName(), result.getName());
        assertEquals(updateRequestDTO.getNickname(), result.getNickname());
        assertEquals(updateRequestDTO.getLocation(), result.getLocation());
        assertEquals(updateRequestDTO.getBio(), result.getBio());
        verify(userProfileRepository, times(1)).findById(testId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_NotFound_ReturnsNull() {
        // Arrange
        when(userProfileRepository.findById(testId)).thenReturn(Optional.empty());

        // Act
        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateRequestDTO);

        // Assert
        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void deleteUserProfile_Success() {
        // Arrange
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(testUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        // Act
        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testId);

        // Assert
        assertNotNull(result);
        assertEquals(testUserProfile.getId(), result.getId());
        verify(userProfileRepository, times(1)).findById(testId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void deleteUserProfile_NotFound_ReturnsNull() {
        // Arrange
        when(userProfileRepository.findById(testId)).thenReturn(Optional.empty());

        // Act
        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testId);

        // Assert
        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void deleteUserProfile_SetsDeletedAt() {
        // Arrange
        UserProfile profileToDelete = testUserProfile.toBuilder().build();
        when(userProfileRepository.findById(testId)).thenReturn(Optional.of(profileToDelete));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile saved = invocation.getArgument(0);
            assertNotNull(saved.getDeletedAt());
            return saved;
        });

        // Act
        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testId);

        // Assert
        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }
}