package io.tarissa.sidating_app_be.restservice;

import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.PostRepository;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;
import io.tarissa.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.post.PostResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestServiceTest {

    @Mock
    private PostRepository postRepository;
    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private PostRestServiceImpl service;

    private UUID postId;
    private UUID userId;
    private UserProfile user;
    private Post post;

    @BeforeEach
    void setUp() {
        postId = UUID.randomUUID();
        userId = UUID.randomUUID();
        user = UserProfile.builder().id(userId).name("Tester").build();
        post = Post.builder()
                .id(postId)
                .userProfileId(userId)
                .userProfile(user)
                .imageUrl("https://x")
                .caption("cap")
                .createdAt(LocalDateTime.now().minusHours(2))
                .build();
    }

    @Test
    void getAll_and_filters() {
        when(postRepository.findAll()).thenReturn(List.of(post));
        List<PostResponseDTO> all = service.getAllPosts();
        assertEquals(1, all.size());

        when(postRepository.findByUserProfileId(userId)).thenReturn(List.of(post));
        assertEquals(1, service.getPostByUserid(userId).size());

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        when(postRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of(post));
        assertEquals(1, service.getPostByDate(date).size());

        when(postRepository.findByUserProfileIdAndCreatedAtBetween(eq(userId), any(), any())).thenReturn(List.of(post));
        assertEquals(1, service.getPostByUseridAndDate(userId, date).size());
    }

    @Test
    void getById_create_update_delete_like() {
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        assertNotNull(service.getPostById(postId));

        when(userProfileRepository.findById(userId)).thenReturn(Optional.of(user));
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));
        PostResponseDTO created = service.createPost(new CreatePostRequestDTO(userId, "https://x", "cap"));
        assertNotNull(created);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        PostResponseDTO updated = service.updatePost(new UpdatePostRequestDTO(postId, userId, "https://y", "cap2"));
        assertNotNull(updated);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        service.deletePost(new DeletePostRequestDTO(postId));
        verify(postRepository, times(1)).delete(any(Post.class));

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        service.likePost(new LikePostRequestDTO(postId, userId));
        verify(postRepository, atLeastOnce()).save(any(Post.class));
    }
}
