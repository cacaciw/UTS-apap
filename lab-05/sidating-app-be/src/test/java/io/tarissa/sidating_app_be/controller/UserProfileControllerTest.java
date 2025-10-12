package io.tarissa.sidating_app_be.controller;

import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
@ActiveProfiles("test")
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();
    private UserProfile dummyProfile;

    @BeforeEach
    void setUp() {
        this.existingId = UUID.randomUUID();
        this.dummyProfile = UserProfile.builder()
                .id(existingId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(dummyProfile);

        List<UserProfile> profiles = List.of(dummyProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(dummyProfile);
        when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.deleteProfile(fakeId)).thenReturn(null);
    }

    @Test
    void testGetAllProfiles() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testGetAllProfilesWithSearch() throws Exception {
        mockMvc.perform(get("/profile").param("search", "Test"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchTerm", "Test"));
    }

    @Test
    void testGetAllProfilesWithEmptySearch() throws Exception {
        mockMvc.perform(get("/profile").param("search", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchTerm", ""));
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        mockMvc.perform(get("/profile/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/detail"))
                .andExpect(model().attributeExists("userProfile"));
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
    void testCreateProfile() throws Exception {
        mockMvc.perform(post("/profile/create")
                        .param("name", "Test User")
                        .param("nickname", "Tester")
                        .param("email", "test@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "2000-01-01")
                        .param("gender", "MALE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testCreateProfileWithValidationErrors() throws Exception {
        mockMvc.perform(post("/profile/create")
                        .param("name", "")
                        .param("nickname", "Tester")
                        .param("email", "invalid-email")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "2000-01-01"))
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
                        .param("name", "Updated User")
                        .param("nickname", "UpdatedNick")
                        .param("email", "updated@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "1999-12-31")
                        .param("gender", "MALE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfileWithValidationErrors() throws Exception {
        mockMvc.perform(put("/profile/update/" + existingId)
                        .param("name", "")
                        .param("nickname", "UpdatedNick")
                        .param("email", "invalid-email")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "1999-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + fakeId)
                        .param("id", fakeId.toString())
                        .param("name", "Not Exist")
                        .param("nickname", "None")
                        .param("email", "none@example.com")
                        .param("phoneNumber", "0812345678")
                        .param("birthdate", "1990-01-01")
                        .param("gender", "MALE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(get("/profile/delete/" + existingId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(get("/profile/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testMatchForm() throws Exception {
        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match-form"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testMatchResult() throws Exception {
        int dummyScore = 85;
        String dummyMessage = "cocok";
        String dummyImage = "https://example.com/image.jpg";
        when(userProfileService.getRandomMatchScore(existingId, fakeId)).thenReturn(dummyScore);
        when(userProfileService.getMatchMessage(dummyScore)).thenReturn(dummyMessage);
        when(userProfileService.getMatchImage(dummyScore)).thenReturn(dummyImage);

        mockMvc.perform(post("/profile/match")
                        .param("user1", existingId.toString())
                        .param("user2", fakeId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match-form"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("score", dummyScore))
                .andExpect(model().attribute("message", dummyMessage))
                .andExpect(model().attribute("imageUrl", dummyImage))
                .andExpect(model().attribute("selectedUser1", existingId))
                .andExpect(model().attribute("selectedUser2", fakeId));
    }
}
