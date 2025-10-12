package io.tarissa.sidating_app_be.service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.PostRepository;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;
import jakarta.websocket.Session;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;

@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private PostRepository postRepository;

    @Override
    public Post createPost(CreatePostDto createPostDto) {
        Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(createPostDto.getUserProfileId());

        if (optionalUserProfile.isEmpty()) {
            return null;
        }

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(createPostDto.getUserProfileId())
                .userProfile(optionalUserProfile.get())
                .imageUrl(createPostDto.getImageUrl())
                .caption(createPostDto.getCaption())
                .isActive(createPostDto.isActive())
                .likes(new ArrayList<>())
                .build();

        return postRepository.save(post);
    }

    @Override
    public List<Post> getAllPosts(UUID userId, String sort) {
        List<Post> filteredPosts = postRepository.findAllByDeletedAtIsNull();
        
        if (userId != null) {
            filteredPosts = filteredPosts.stream()
                    .filter(p -> p.getUserProfileId() != null && p.getUserProfileId().equals(userId))
                    .toList();
        }

        filteredPosts = filteredPosts.stream()
                .sorted((p1, p2) -> {
                    if (p1.getCreatedAt() == null && p2.getCreatedAt() == null) return 0;
                    if (p1.getCreatedAt() == null) return 1;
                    if (p2.getCreatedAt() == null) return -1;
                    int comparison = p1.getCreatedAt().compareTo(p2.getCreatedAt());
                    return "asc".equalsIgnoreCase(sort) ? comparison : -comparison;
                })
                .toList();
        
        return filteredPosts;
    }

    @Override
    public Post getPost(UUID id) {
        return postRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
    }

    @Override
    public Post updatePost(UpdatePostDto updatePostDto) {
        Optional<Post> existingPost = postRepository.findByIdAndDeletedAtIsNull(updatePostDto.getId());
        if (existingPost.isEmpty()) {
            return null;
        }

        Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(updatePostDto.getUserProfileId());
        if (optionalUserProfile.isEmpty()) {
            return null;
        }

        Post post = existingPost.get();
        post.setUserProfileId(updatePostDto.getUserProfileId());
        post.setUserProfile(optionalUserProfile.get());
        post.setImageUrl(updatePostDto.getImageUrl());
        post.setCaption(updatePostDto.getCaption());
        post.setActive(updatePostDto.isActive());

        return postRepository.save(post);
    }

    @Override
    public Post deletePost(UUID id) {
        Optional<Post> post = postRepository.findByIdAndDeletedAtIsNull(id);
        if (post.isPresent()) {
            Post p = post.get();
            p.setDeletedAt(LocalDateTime.now());
            return postRepository.save(p);
        }
        return null;
    }

    @Override
    public Post likePost(UUID postId, UUID userId) {
        Optional<Post> postOptional = postRepository.findByIdAndDeletedAtIsNull(postId);
        Optional<UserProfile> userOptional = userProfileRepository.findById(userId);

        if (postOptional.isEmpty() || userOptional.isEmpty()) {
            return null;
        }

        Post post = postOptional.get();
        UserProfile user = userOptional.get();

        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }

        boolean alreadyLiked = post.getLikes().stream()
                .anyMatch(u -> u.getId().equals(userId));
        if (!alreadyLiked) {
            post.getLikes().add(user);
        } else {
            post.getLikes().removeIf(u -> u.getId().equals(userId));
        }

        return postRepository.save(post);
    }

    @Override
    public List<ReadPostDto> getAllPostsAsDto(UUID userId, String sort) {
        List<Post> posts = getAllPosts(userId, sort);
        return posts.stream()
                .map(this::convertToReadDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadPostDto getPostAsDto(UUID id) {
        Post post = getPost(id);
        if (post == null) {
            return null;
        }
        return convertToReadDto(post);
    }

    private ReadPostDto convertToReadDto(Post post) {
        int likeCount = post.getLikes() != null ? post.getLikes().size() : 0;
        String timeAgo = calculateTimeAgo(post.getCreatedAt());
        String userProfileName = post.getUserProfile() != null ? post.getUserProfile().getName() : "Unknown";
        
        List<String> likeNames = post.getLikes() != null ? 
            post.getLikes().stream()
                .map(UserProfile::getName)
                .collect(Collectors.toList()) : 
            new ArrayList<>();

        return ReadPostDto.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .userProfileName(userProfileName)
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likeNames)
                .likeCount(likeCount)
                .timeAgo(timeAgo)
                .build();
    }

    private String calculateTimeAgo(LocalDateTime createdAt) {
        if (createdAt == null) {
            return "Unknown";
        }

        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        long hours = duration.toHours();
        long days = duration.toDays();
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;

        if (hours < 1) {
            return "Just Now";
        } else if (hours < 24) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (days < 7) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (weeks < 4) {
            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        } else if (months < 12) {
            return months + " month" + (months > 1 ? "s" : "") + " ago";
        } else {
            return years + " year" + (years > 1 ? "s" : "") + " ago";
        }
    }
}

