package io.tarissa.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.tarissa.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.tarissa.sidating_app_be.restservice.UserProfileRestService;
import io.tarissa.sidating_app_be.service.UserProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = UserProfileRestController.class, excludeAutoConfiguration = org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class)
class UserProfileRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileRestService userProfileRestService;

    // Prevent JPA metamodel/auditing initialization in @WebMvcTest
    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    // Satisfy CommandLineRunner dependency in application context
    @MockBean
    private UserProfileService userProfileService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserProfileResponseDTO sample(UUID id) {
        return UserProfileResponseDTO.builder()
                .id(id)
                .name("Alice")
                .nickname("Ali")
                .birthdate(LocalDate.of(2000,1,1))
                .gender("FEMALE")
                .email("a@a.com")
                .phoneNumber("081")
                .isActive(true)
                .build();
    }

    @Test
    void list_and_search() throws Exception {
        when(userProfileRestService.getAllUserProfile()).thenReturn(List.of(sample(UUID.randomUUID())));
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        when(userProfileRestService.searchUserProfilesByName("ali")).thenReturn(List.of(sample(UUID.randomUUID())));
        mockMvc.perform(get("/api/profile").param("search", "ali"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)));
    }

    @Test
    void view_found_and_notfound() throws Exception {
        UUID id = UUID.randomUUID();
        when(userProfileRestService.getUserProfile(id)).thenReturn(sample(id));
        mockMvc.perform(get("/api/profile/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(id.toString())));

        UUID missing = UUID.randomUUID();
        when(userProfileRestService.getUserProfile(missing)).thenReturn(null);
        mockMvc.perform(get("/api/profile/" + missing))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void create_validation_and_success() throws Exception {
        AddUserProfileRequestDTO ok = new AddUserProfileRequestDTO();
        ok.setName("A");
        ok.setNickname("N");
        ok.setEmail("a@a.com");
        ok.setPhoneNumber("081");
        ok.setBirthdate(LocalDate.of(2000,1,1));
        ok.setGender("MALE");
        ok.setLocation("Jakarta");
        ok.setBio("Bio");
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(sample(UUID.randomUUID()));

        mockMvc.perform(post("/api/profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ok)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is(201)))
                .andExpect(jsonPath("$.data").exists());

        AddUserProfileRequestDTO bad = new AddUserProfileRequestDTO();
        mockMvc.perform(post("/api/profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_validation_success_notfound() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateUserProfileRequestDTO req = new UpdateUserProfileRequestDTO();
        req.setId(id);
        req.setName("A");
        req.setNickname("N");
        req.setEmail("a@a.com");
        req.setPhoneNumber("081");
        req.setBirthdate(LocalDate.of(2000,1,1));
        req.setGender("MALE");
        req.setLocation("Jakarta");
        req.setBio("Bio");
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(sample(id));

        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.data.id", is(id.toString())));

        UpdateUserProfileRequestDTO bad = new UpdateUserProfileRequestDTO();
        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());

        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class))).thenReturn(null);
        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void delete_found_and_notfound() throws Exception {
        UUID id = UUID.randomUUID();
        when(userProfileRestService.deleteUserProfile(id)).thenReturn(sample(id));
        mockMvc.perform(delete("/api/profile/delete/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)));

        UUID missing = UUID.randomUUID();
        when(userProfileRestService.deleteUserProfile(missing)).thenReturn(null);
        mockMvc.perform(delete("/api/profile/delete/" + missing))
                .andExpect(status().isNotFound());
    }
}
