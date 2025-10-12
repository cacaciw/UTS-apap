package io.tarissa.sidating_app_be.service;

import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.PostRepository;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;
import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private PostServiceImpl postService;

    private UserProfile testUser;
    private Post testPost;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        testUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .email("test@example.com")
                .birthdate(LocalDate.of(2000,1,1))
                .build();

        testPost = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl("https://example.com/test.jpg")
                .caption("Test Caption")
                .createdAt(LocalDateTime.now().minusHours(2))
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(testUser.getId())
                .imageUrl("https://example.com/test.jpg")
                .caption("Test Caption")
                .isActive(true)
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(testPost.getId())
                .userProfileId(testUser.getId())
                .imageUrl("https://example.com/updated.jpg")
                .caption("Updated Caption")
                .isActive(true)
                .build();
    }

    @Test
    void testCreatePost_UsesDto() {
        when(userProfileRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        Post result = postService.createPost(createPostDto);

        assertNotNull(result);
        assertEquals(createPostDto.getCaption(), result.getCaption());
        assertEquals(createPostDto.getImageUrl(), result.getImageUrl());
        assertEquals(testUser.getId(), result.getUserProfileId());
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePost_UsesDto() {
        when(postRepository.findByIdAndDeletedAtIsNull(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        Post result = postService.updatePost(updatePostDto);
        assertNotNull(result);
        assertEquals(updatePostDto.getCaption(), result.getCaption());
        assertEquals(updatePostDto.getImageUrl(), result.getImageUrl());
    }

    @Test
    void testSoftDelete_SetsDeletedAtAndSaves() {
        when(postRepository.findByIdAndDeletedAtIsNull(testPost.getId())).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));

        Post deleted = postService.deletePost(testPost.getId());
        assertNotNull(deleted);
        assertNotNull(deleted.getDeletedAt());
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testValidation_CreatePostDto_ImageUrlRequired() {
        CreatePostDto invalid = CreatePostDto.builder()
                .userProfileId(testUser.getId())
                .caption("x")
                .isActive(true)
                .build();
        Set<ConstraintViolation<CreatePostDto>> violations = validator.validate(invalid);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("imageUrl")));
    }

    @Test
    void testValidation_UpdatePostDto_IdRequired() {
        UpdatePostDto invalid = UpdatePostDto.builder()
                .userProfileId(testUser.getId())
                .imageUrl("https://example.com/u.jpg")
                .caption("x")
                .isActive(true)
                .build();
        Set<ConstraintViolation<UpdatePostDto>> violations = validator.validate(invalid);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id")));
    }

    @Test
    void testReadPostDto_TimeAgoAndLikeCount() {
        when(postRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(testPost));
        List<ReadPostDto> dtos = postService.getAllPostsAsDto(null, "desc");
        assertEquals(1, dtos.size());
        ReadPostDto dto = dtos.get(0);
        assertEquals("Test User", dto.getUserProfileName());
        assertEquals(0, dto.getLikeCount());
        assertEquals("2 hours ago", dto.getTimeAgo());
    }

    @Test
    void testReadPostDto_TimeAgoThresholds() {
        Post pNow = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusMinutes(10))
                .build();
        Post pDay = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusHours(26))
                .build();
        Post pWeek = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusDays(8))
                .build();
        Post pMonth = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusWeeks(5))
                .build();
        Post pYear = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusMonths(12))
                .build();
        when(postRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(pNow, pDay, pWeek, pMonth, pYear));
        List<ReadPostDto> dtos = postService.getAllPostsAsDto(null, "desc");
        List<String> times = dtos.stream().map(ReadPostDto::getTimeAgo).toList();
        assertTrue(times.contains("Just Now"));
        assertTrue(times.stream().anyMatch(s -> s.equals("1 day ago") || s.endsWith(" days ago")));
        assertTrue(times.contains("1 week ago") || times.stream().anyMatch(s -> s.endsWith(" weeks ago")));
        assertTrue(times.contains("1 month ago") || times.stream().anyMatch(s -> s.endsWith(" months ago")));
        assertTrue(times.contains("1 year ago") || times.stream().anyMatch(s -> s.endsWith(" years ago")));
    }

    @Test
    void testGetAllPosts_SortingAscDescAndFilter() {
        Post older = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusDays(2))
                .build();
        Post newer = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now().minusHours(1))
                .build();
        when(postRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(older, newer));

        List<Post> desc = postService.getAllPosts(null, "desc");
        assertEquals(newer.getId(), desc.get(0).getId());

        List<Post> asc = postService.getAllPosts(null, "asc");
        assertEquals(older.getId(), asc.get(0).getId());

        // filter by userId
        UUID otherUser = UUID.randomUUID();
        Post otherUserPost = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(otherUser)
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now())
                .build();
        when(postRepository.findAllByDeletedAtIsNull()).thenReturn(Arrays.asList(older, otherUserPost));
        List<Post> filtered = postService.getAllPosts(testUser.getId(), "desc");
        assertTrue(filtered.stream().allMatch(p -> testUser.getId().equals(p.getUserProfileId())));
    }

    @Test
    void testLikePost_ToggleAddAndRemove() {
        Post p = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(testUser.getId())
                .userProfile(testUser)
                .imageUrl(testPost.getImageUrl())
                .caption(testPost.getCaption())
                .createdAt(LocalDateTime.now())
                .likes(new ArrayList<>())
                .build();
        when(postRepository.findByIdAndDeletedAtIsNull(p.getId())).thenReturn(Optional.of(p));
        when(userProfileRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));

        // like add
        Post liked = postService.likePost(p.getId(), testUser.getId());
        assertEquals(1, liked.getLikes().size());

        // like toggle remove
        when(postRepository.findByIdAndDeletedAtIsNull(p.getId())).thenReturn(Optional.of(liked));
        Post unliked = postService.likePost(p.getId(), testUser.getId());
        assertEquals(0, unliked.getLikes().size());
    }
}