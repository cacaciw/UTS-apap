package io.tarissa.sidating_app_be.service;

import io.tarissa.sidating_app_be.model.Posts;
import io.tarissa.sidating_app_be.model.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.*;

public class PostServiceTest {
    private PostServiceImpl postService;
    private UserProfileServiceImpl userService;
    private UserProfile user;
    private UserProfile user1;
    private Posts post;
    private Posts post1;
    private Posts noUserPost;
    private Posts fakePost;

    @BeforeEach
    void setUp() {
        userService = new UserProfileServiceImpl();
        postService = new PostServiceImpl(userService);

        user = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User")
                .gender("MALE")
                .birthdate(LocalDate.of(2000,1,1))
                .build();
        userService.createUserProfile(user);

        user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User1")
                .gender("MALE")
                .birthdate(LocalDate.of(2000,1,1))
                .build();
        userService.createUserProfile(user1);

        post = Posts.builder()
                .userProfileId(user.getId())
                .caption("Hello")
                .build();

        post1 = Posts.builder()
                .userProfileId(user.getId())
                .caption("World")
                .build();
        
        noUserPost = Posts.builder()
                .caption("World")
                .build();

        fakePost = Posts.builder()
                .id(UUID.randomUUID())
                .userProfileId(user.getId())
                .caption("Fake")
                .build();
    }

    @Test
    void testCreateAndGetPost() {
        Posts created = postService.createPost(post);
        Posts created1 = postService.createPost(post1);
        Posts noUserPostCreated = postService.createPost(noUserPost);
        assertNotNull(created);
        assertNotNull(created1);
        assertNotNull(postService.getPost(created.getId()));
        assertNull(postService.getPost(UUID.randomUUID()));
        assertNull(noUserPostCreated);
        assertEquals(2, postService.getAllPosts(null, "desc").size());
    }

    @Test
    void testGetAllPostWithFilterAndSort() throws InterruptedException {
        Posts created1 = postService.createPost(post);
        Thread.sleep(10);
        Posts created2 = postService.createPost(post1);
        assertEquals(2, postService.getAllPosts(null, "desc").size());
        assertEquals(created2.getId(), postService.getAllPosts(null, "desc").get(0).getId());
        assertEquals(created1.getId(), postService.getAllPosts(null, "asc").get(0).getId());
        assertEquals(2, postService.getAllPosts(user.getId(), "desc").size());
        assertEquals(0, postService.getAllPosts(user1.getId(), "desc").size());
    }

    @Test
    void testUpdatePost() {
        Posts created = postService.createPost(post);
        Posts updated = postService.updatePost(created);
        Posts fakePostUpdate = postService.updatePost(fakePost);
        Posts noProfileCreated = postService.createPost(post1);
        userService.deleteUserProfile(user.getId());
        Posts noProfileUpdated = postService.updatePost(noProfileCreated);
        assertNotNull(updated);
        assertNull(fakePostUpdate);
        assertNull(noProfileUpdated);
    }

    @Test
    void testDeletePost() {
        Posts created = postService.createPost(post);
        Posts deletedNoPost = postService.deletePost(UUID.randomUUID());
        Posts deleted = postService.deletePost(created.getId());
        assertNotNull(deleted);
        assertNull(postService.getPost(created.getId()));
        assertNull(deletedNoPost);
    }

    @Test
    void testLikePost() {
        Posts created = postService.createPost(post);
        Posts liked = postService.likePost(created.getId(), user.getId());
        assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
        assertNotNull(liked);
        assertEquals(1, liked.getLikes().size());
        assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
        assertNull(postService.likePost(created.getId(), UUID.randomUUID()));
        
        Posts unliked = postService.likePost(created.getId(), user.getId());
        assertNotNull(unliked);
        assertEquals(0, unliked.getLikes().size());
    }
}