package io.tarissa.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.tarissa.sidating_app_be.service.PostService;
import io.tarissa.sidating_app_be.service.UserProfileService;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;
import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.model.UserProfile;

import java.util.List;
import java.util.UUID;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PostsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @MockBean
    private UserProfileService userProfileService;

    private UUID postId;
    private UUID userId;
    private Post postEntity;

    @BeforeEach
    void setUp() {
        postId = UUID.randomUUID();
        userId = UUID.randomUUID();

        List<ReadPostDto> posts = List.of(
                ReadPostDto.builder()
                        .id(postId)
                        .userProfileId(userId)
                        .userProfileName("Tester")
                        .caption("Hello")
                        .likeCount(0)
                        .timeAgo("Just Now")
                        .build()
        );

        postEntity = Post.builder().id(postId).userProfileId(userId).userProfile(UserProfile.builder().id(userId).name("Tester").build()).imageUrl("https://x").caption("c").build();

        when(postService.getAllPostsAsDto(null, "desc")).thenReturn(posts);
        when(userProfileService.getAllUserProfiles()).thenReturn(List.of(UserProfile.builder().id(userId).name("Tester").build()));
    }

    @Test
    void testViewAll_UsesReadPostDto() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(view().name("posts/view-all"));
    }

    @Test
    void testViewAll_WithUserFilterAndSort() throws Exception {
        when(postService.getAllPostsAsDto(eq(userId), eq("asc"))).thenReturn(Arrays.asList());
        mockMvc.perform(get("/posts").param("userId", userId.toString()).param("sort", "asc"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attribute("selectedUser", userId))
                .andExpect(model().attribute("selectedSort", "asc"))
                .andExpect(view().name("posts/view-all"));
    }

    @Test
    void testViewPost_Found() throws Exception {
        when(postService.getPost(postId)).thenReturn(postEntity);
        when(userProfileService.getAllUserProfiles()).thenReturn(List.of());
        mockMvc.perform(get("/posts/" + postId))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(view().name("posts/detail"));
    }

    @Test
    void testViewPost_NotFound() throws Exception {
        when(postService.getPost(any(UUID.class))).thenReturn(null);
        mockMvc.perform(get("/posts/" + UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testCreatePostForm() throws Exception {
        when(userProfileService.getAllUserProfiles()).thenReturn(List.of());
        mockMvc.perform(get("/posts/create"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(view().name("posts/form"));
    }

    @Test
    void testCreatePost_Success() throws Exception {
        when(postService.createPost(any(CreatePostDto.class))).thenReturn(postEntity);
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", userId.toString())
                        .param("imageUrl", "https://example.com/x.jpg")
                        .param("caption", "hey"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void testCreatePost_FailedService() throws Exception {
        when(postService.createPost(any(CreatePostDto.class))).thenReturn(null);
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", userId.toString())
                        .param("imageUrl", "https://example.com/x.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void testUpdatePostForm_Found() throws Exception {
        when(postService.getPost(postId)).thenReturn(postEntity);
        when(userProfileService.getAllUserProfiles()).thenReturn(List.of());
        mockMvc.perform(get("/posts/update/" + postId))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(view().name("posts/form"));
    }

    @Test
    void testUpdatePostForm_NotFound() throws Exception {
        when(postService.getPost(any(UUID.class))).thenReturn(null);
        mockMvc.perform(get("/posts/update/" + UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdatePost_Success() throws Exception {
        when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(postEntity);
        mockMvc.perform(put("/posts/update/" + postId)
                        .param("id", postId.toString())
                        .param("userProfileId", userId.toString())
                        .param("imageUrl", "https://example.com/y.jpg")
                        .param("caption", "updated"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void testUpdatePost_NotFound() throws Exception {
        when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(null);
        mockMvc.perform(put("/posts/update/" + postId)
                        .param("id", postId.toString())
                        .param("userProfileId", userId.toString())
                        .param("imageUrl", "https://example.com/y.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    void testDeletePost_Success() throws Exception {
        when(postService.deletePost(postId)).thenReturn(postEntity);
        mockMvc.perform(delete("/posts/delete/" + postId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void testDeletePost_NotFound() throws Exception {
        when(postService.deletePost(any(UUID.class))).thenReturn(null);
        mockMvc.perform(delete("/posts/delete/" + UUID.randomUUID()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    void testLikePost_Success() throws Exception {
        when(postService.likePost(eq(postId), eq(userId))).thenReturn(postEntity);
        mockMvc.perform(post("/posts/" + postId + "/like").param("userId", userId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + postId))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void testLikePost_Failure() throws Exception {
        when(postService.likePost(any(UUID.class), any(UUID.class))).thenReturn(null);
        mockMvc.perform(post("/posts/" + postId + "/like").param("userId", userId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + postId))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}