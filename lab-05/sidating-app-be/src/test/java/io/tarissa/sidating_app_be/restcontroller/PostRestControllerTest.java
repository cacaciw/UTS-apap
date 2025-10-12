package io.tarissa.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.tarissa.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.tarissa.sidating_app_be.restservice.PostRestService;
import io.tarissa.sidating_app_be.service.UserProfileService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostRestController.class)
class PostRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostRestService postRestService;

    // Satisfy CommandLineRunner bean dependency in application context
    @MockBean
    private UserProfileService userProfileService;

    // Prevent JPA metamodel/auditing initialization in @WebMvcTest
    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Autowired
    private ObjectMapper objectMapper;

    private PostResponseDTO createSamplePost(UUID id, UUID userId) {
        return PostResponseDTO.builder()
                .id(id)
                .userProfileId(userId)
                .userProfileName("Tester")
                .imageUrl("https://example.com/image.jpg")
                .caption("Hello world!")
                .createdAt(LocalDateTime.now())
                .likes(List.of())
                .likeCount(0)
                .timeAgo("Just now")
                .build();
    }

    @Test
    void getAllPost_shouldReturnOk() throws Exception {
        when(postRestService.getAllPosts()).thenReturn(List.of(createSamplePost(UUID.randomUUID(), UUID.randomUUID())));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.message", is("Posts retrieved successfully")))
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(postRestService, times(1)).getAllPosts();
    }

    @Test
    void getPostDetail_found_and_notFound() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(postRestService.getPostById(id)).thenReturn(createSamplePost(id, userId));

        mockMvc.perform(get("/api/posts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(200)))
                .andExpect(jsonPath("$.data.id", is(id.toString())))
                .andExpect(jsonPath("$.data.userProfileName", is("Tester")));

        // not found case
        UUID missing = UUID.randomUUID();
        when(postRestService.getPostById(missing)).thenReturn(null);

        mockMvc.perform(get("/api/posts/{id}", missing))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void createPost_shouldReturnOk() throws Exception {
        UUID userId = UUID.randomUUID();
        // your DTO appears to have a constructor (userProfileId, imageUrl, caption)
        CreatePostRequestDTO request = new CreatePostRequestDTO(userId, "https://example.com/image.jpg", "New Post");

        PostResponseDTO response = createSamplePost(UUID.randomUUID(), userId);
        when(postRestService.createPost(Mockito.any(CreatePostRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/posts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Post created successfully")));

        verify(postRestService, times(1)).createPost(Mockito.any(CreatePostRequestDTO.class));
    }

    @Test
    void updatePost_shouldReturnOk() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        // UpdatePostRequestDTO(id, userProfileId, imageUrl, caption)
        UpdatePostRequestDTO req = new UpdatePostRequestDTO(id, userId, "https://example.com/updated.jpg", "Updated caption");

        PostResponseDTO resp = createSamplePost(id, userId);
        resp.setCaption("Updated caption");
        when(postRestService.updatePost(Mockito.any(UpdatePostRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(put("/api/posts/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Post updated successfully")))
                .andExpect(jsonPath("$.data.caption", is("Updated caption")));

        verify(postRestService, times(1)).updatePost(Mockito.any(UpdatePostRequestDTO.class));
    }

    @Test
    void deletePost_shouldReturnOk() throws Exception {
        DeletePostRequestDTO req = new DeletePostRequestDTO(UUID.randomUUID());

        // service does nothing (void)
        doNothing().when(postRestService).deletePost(Mockito.any(DeletePostRequestDTO.class));

        mockMvc.perform(delete("/api/posts/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));

        verify(postRestService, times(1)).deletePost(Mockito.any(DeletePostRequestDTO.class));
    }

    @Test
    void likePost_shouldReturnOk() throws Exception {
        // based on your code earlier LikePostRequestDTO likely has constructor (id, userProfileId)
        UUID postId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LikePostRequestDTO req = new LikePostRequestDTO(postId, userId);

        when(postRestService.likePost(Mockito.any(LikePostRequestDTO.class))).thenReturn(createSamplePost(postId, userId));

        mockMvc.perform(post("/api/posts/like")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Post like successfully")));

        verify(postRestService, times(1)).likePost(Mockito.any(LikePostRequestDTO.class));
    }

    @Test
    void createPost_shouldReturnBadRequest_whenValidationFails() throws Exception {
        // Missing required fields (invalid DTO)
        CreatePostRequestDTO badRequest = new CreatePostRequestDTO();
        
        mockMvc.perform(post("/api/posts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString(";"))); // from error aggregation
    }

}
