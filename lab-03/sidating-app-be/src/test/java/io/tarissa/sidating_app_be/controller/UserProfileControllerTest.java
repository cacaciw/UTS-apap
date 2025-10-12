package io.tarissa.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.service.UserProfileService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();
    private UserProfile dummyProfile;

    @BeforeEach
    void setUp() {
        CreateUserDto createUserDto = CreateUserDto.builder()
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        this.existingId = UUID.randomUUID();
        this.dummyProfile = UserProfile.builder()
                .id(existingId)
                .name(createUserDto.getName())
                .nickname(createUserDto.getNickname())
                .email(createUserDto.getEmail())
                .phoneNumber(createUserDto.getPhoneNumber())
                .birthdate(createUserDto.getBirthdate())
                .gender("MALE")
                .build();

        when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(dummyProfile);

        List<ReadUserProfileDto> readDtos = List.of(
                ReadUserProfileDto.builder().id(existingId).name("Test User").age(25).ageGroup("18-25").build()
        );
        when(userProfileService.getAllUserProfilesAsDto()).thenReturn(readDtos);
        when(userProfileService.searchUserProfilesByName("john")).thenReturn(readDtos);
        when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.getUserProfileAsDto(existingId)).thenReturn(readDtos.get(0));
        when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(dummyProfile);
        when(userProfileService.deleteUserProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.deleteUserProfile(fakeId)).thenReturn(null);
    }

    @Test
    void testGetAllProfiles_UsesReadDtos() throws Exception {
        mockMvc.perform(get("/profile"))
               .andExpect(status().isOk())
               .andExpect(model().attributeExists("userProfiles"))
               .andExpect(view().name("profile/view-all"));
    }

    @Test
    void testSearchProfiles_ParamHandled() throws Exception {
        mockMvc.perform(get("/profile").param("search", "john"))
               .andExpect(status().isOk())
               .andExpect(model().attributeExists("userProfiles"))
               .andExpect(model().attribute("search", "john"))
               .andExpect(view().name("profile/view-all"));
    }

    @Test
    void testSearchProfiles_EmptyShowsAll() throws Exception {
        mockMvc.perform(get("/profile").param("search", ""))
               .andExpect(status().isOk())
               .andExpect(model().attributeExists("userProfiles"))
               .andExpect(view().name("profile/view-all"));
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        mockMvc.perform(get("/profile/" + existingId))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("userProfile"))
                .andExpect(view().name("profile/detail"));
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        mockMvc.perform(get("/profile/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(get("/profile/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testCreateProfileSuccess() throws Exception {
        mockMvc.perform(post("/profile/create")
                        .param("name", "Test User")
                        .param("nickname", "Tester")
                        .param("email", "test@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "2000-01-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testCreateProfile_InvalidValidationRerendersForm() throws Exception {
        mockMvc.perform(post("/profile/create")
                        .param("name", "")
                        .param("nickname", "")
                        .param("email", "invalid")
                        .param("phoneNumber", "bad")
                        .param("birthdate", "3000-01-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void testFormEditProfileFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("userProfile"))
                .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdateProfileFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + existingId)
                        .param("id", existingId.toString())
                        .param("name", "Updated User")
                        .param("nickname", "UpdatedNick")
                        .param("email", "updated@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "1999-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfile_InvalidValidationRerendersForm() throws Exception {
        mockMvc.perform(put("/profile/update/" + existingId)
                        .param("id", existingId.toString())
                        .param("name", "")
                        .param("nickname", "")
                        .param("email", "invalid")
                        .param("phoneNumber", "bad")
                        .param("birthdate", "3000-01-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(null);
        mockMvc.perform(put("/profile/update/" + existingId)
                        .param("id", existingId.toString())
                        .param("name", "Updated User")
                        .param("nickname", "UpdatedNick")
                        .param("email", "updated@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "1999-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + existingId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testMatchFormLoads() throws Exception {
        when(userProfileService.getAllUserProfiles()).thenReturn(List.of());
        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testCalculateMatch_ShowsErrorOnInvalidUsers() throws Exception {
        when(userProfileService.getUserProfile(any(UUID.class))).thenReturn(null);
        mockMvc.perform(post("/profile/match")
                        .param("user1", UUID.randomUUID().toString())
                        .param("user2", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    void testCalculateMatch_MessageBuckets() throws Exception {
        UUID u1 = existingId;
        UUID u2 = UUID.randomUUID();
        UserProfile other = UserProfile.builder().id(u2).name("Other").gender("FEMALE").build();
        when(userProfileService.getUserProfile(u2)).thenReturn(other);

        when(userProfileService.calculateLoveMatchScore("MALE", "FEMALE")).thenReturn(45);
        mockMvc.perform(post("/profile/match").param("user1", u1.toString()).param("user2", u2.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("message", "Sebatas Teman"))
                .andExpect(model().attributeExists("imageUrl"));

        when(userProfileService.calculateLoveMatchScore("MALE", "FEMALE")).thenReturn(65);
        mockMvc.perform(post("/profile/match").param("user1", u1.toString()).param("user2", u2.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("message", "Teman Sejati"))
                .andExpect(model().attributeExists("imageUrl"));

        when(userProfileService.calculateLoveMatchScore("MALE", "FEMALE")).thenReturn(85);
        mockMvc.perform(post("/profile/match").param("user1", u1.toString()).param("user2", u2.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("message", "Cocok"))
                .andExpect(model().attributeExists("imageUrl"));

        when(userProfileService.calculateLoveMatchScore("MALE", "FEMALE")).thenReturn(99);
        mockMvc.perform(post("/profile/match").param("user1", u1.toString()).param("user2", u2.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("message", "Cinta Abadi"))
                .andExpect(model().attributeExists("imageUrl"));
    }
}