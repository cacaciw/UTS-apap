package io.tarissa.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({PostsController.class, UserProfileController.class})
class PostsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostsController postsController;

    @Autowired
    private UserProfileController userProfileController;

    private UUID existingPostId;
    private UUID fakePostId = UUID.randomUUID();
    private UUID validUserId;

    @BeforeEach
    void setUp() {
        // Grab an existing post from the controller's in-memory DB
        existingPostId = postsController.getAllPosts().get(0).getId();
        // Grab a valid user to use when creating/updating posts
        validUserId = userProfileController.getAllUserProfiles().get(0).getId();
    }

    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute("selectedUserId", (Object) null))
                .andExpect(model().attribute("selectedOrder", "newest"));
    }

    @Test
    void testGetPostByIdFound() throws Exception {
        mockMvc.perform(get("/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/detail"))
                .andExpect(model().attributeExists("post"));
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
        mockMvc.perform(get("/posts/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreatePost() throws Exception {
        mockMvc.perform(get("/posts/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void testCreatePostSuccess() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("caption", "New Test Post")
                        .param("imageUrl", "https://example.com/new.jpg")
                        .param("userProfileId", validUserId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testCreatePostMissingUser() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("caption", "Post without user")
                        .param("imageUrl", "https://example.com/missing.jpg"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    void testFormEditPostFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attribute("postsId", existingPostId))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void testFormEditPostNotFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdatePostFound() throws Exception {
        mockMvc.perform(put("/posts/update/" + existingPostId)
                        .param("caption", "Updated Post")
                        .param("imageUrl", "https://example.com/updated.jpg")
                        .param("userProfileId", validUserId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testUpdatePostNotFound() throws Exception {
        mockMvc.perform(put("/posts/update/" + fakePostId)
                        .param("caption", "Ghost Post")
                        .param("imageUrl", "https://example.com/ghost.jpg")
                        .param("userProfileId", validUserId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostFound() throws Exception {
        mockMvc.perform(delete("/posts/delete/" + existingPostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostNotFound() throws Exception {
        mockMvc.perform(delete("/posts/delete/" + fakePostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }
}
