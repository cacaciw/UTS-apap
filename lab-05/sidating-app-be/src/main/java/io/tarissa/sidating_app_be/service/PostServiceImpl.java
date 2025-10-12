package io.tarissa.sidating_app_be.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.model.UserProfile;

import io.tarissa.sidating_app_be.repository.PostRepository;

@Service
public class PostServiceImpl implements PostService {

    private final UserProfileService userProfileService;
    private final PostRepository postRepository;

    public PostServiceImpl(UserProfileService userProfileService, PostRepository postRepository) {
        this.userProfileService = userProfileService;
        this.postRepository = postRepository;
    }
    
    @Override
    public Post createPost(CreatePostDto createPostDto) {
        Optional<UserProfile> optionalUserProfile = userProfileService.getAllUserProfile().stream()
                        .filter(user -> user.getId().equals(createPostDto.getUserProfileId()))
                                .findFirst();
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
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return postRepository.save(post);
    }

    @Override
    public List<Post> getAllPost(UUID userId, String sort) {
        List<Post> allPosts = postRepository.findAll();
        
        List<Post> filteredPosts = new ArrayList<>(allPosts);

        if (userId != null) {
            filteredPosts = filteredPosts.stream()
                    .filter(p -> p.getUserProfile() != null && p.getUserProfile().getId().equals(userId))
                    .collect(Collectors.toList());
        }

        filteredPosts = filteredPosts.stream()
                .sorted((p1, p2) -> {
                    if ("asc".equalsIgnoreCase(sort)) {
                        return p1.getCreatedAt().compareTo(p2.getCreatedAt());
                    } else {
                        return p2.getCreatedAt().compareTo(p1.getCreatedAt());
                    }
                })
                .collect(Collectors.toList());

        return filteredPosts;
    }

    @Override
    public List<ReadPostDto> getAllPostDto(UUID userId, String sort) {
        List<Post> allPosts = postRepository.findAll();
        
        List<Post> filteredPosts = new ArrayList<>(allPosts);

        if (userId != null) {
            filteredPosts = filteredPosts.stream()
                    .filter(p -> p.getUserProfile() != null && p.getUserProfile().getId().equals(userId))
                    .collect(Collectors.toList());
        }

        filteredPosts = filteredPosts.stream()
                .sorted((p1, p2) -> {
                    if ("asc".equalsIgnoreCase(sort)) {
                        return p1.getCreatedAt().compareTo(p2.getCreatedAt());
                    } else {
                        return p2.getCreatedAt().compareTo(p1.getCreatedAt());
                    }
                })
                .collect(Collectors.toList());

        return filteredPosts.stream()
                .map(this::convertToReadPostDto)
                .collect(Collectors.toList());
    }

    @Override
    public Post getPost(UUID id) {
        return postRepository.findById(id).orElse(null);
    }

    @Override
    public Post updatePost(UpdatePostDto updatePostDto) {
        Optional<Post> existingPostOpt = postRepository.findById(updatePostDto.getId());
        if (existingPostOpt.isEmpty()) {
            return null;
        }
        
        Post existingPost = existingPostOpt.get();
        Optional<UserProfile> optionalUserProfile = userProfileService.getAllUserProfile().stream()
                .filter(user -> user.getId().equals(updatePostDto.getUserProfileId()))
                .findFirst();
        if (optionalUserProfile.isEmpty()) {
            return null;
        }
        
        existingPost.setUserProfile(optionalUserProfile.get());
        existingPost.setUserProfileId(updatePostDto.getUserProfileId());
        existingPost.setImageUrl(updatePostDto.getImageUrl());
        existingPost.setCaption(updatePostDto.getCaption());
        existingPost.setActive(updatePostDto.isActive());
        existingPost.setUpdatedAt(LocalDateTime.now());
        
        return postRepository.save(existingPost);
    }
    
    @Override
    public Post deletePost(UUID id) {
        Post post = getPost(id);
        if (post == null) {
            return null;
        }

        // Soft delete
        post.setDeletedAt(LocalDateTime.now());
        return postRepository.save(post);
    }


    @Override
    public Post likePost(UUID postId, UUID userId) {
        Post post = getPost(postId);
        if (post == null) return null;

        UserProfile user = userProfileService.getUserProfile(userId);
        if (user == null) return null;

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

    private ReadPostDto convertToReadPostDto(Post post) {
    String userProfileName = "Unknown User";
    if (post.getUserProfile() != null) {
        userProfileName = post.getUserProfile().getName();
    }
    
    String timeAgo = "Unknown time";
    if (post.getCreatedAt() != null) {
        LocalDateTime now = LocalDateTime.now();
        long hours = ChronoUnit.HOURS.between(post.getCreatedAt(), now);
        long days = ChronoUnit.DAYS.between(post.getCreatedAt(), now);
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;
        
        if (hours < 1) {
            timeAgo = "Just Now";
        } else if (hours < 24) {
            timeAgo = hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (days < 7) {
            timeAgo = days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (weeks < 4) {
            timeAgo = weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        } else if (months < 12) {
            timeAgo = months + " month" + (months > 1 ? "s" : "") + " ago";
        } else {
            timeAgo = years + " year" + (years > 1 ? "s" : "") + " ago";
        }
    }
    
    List<String> likes = new ArrayList<>();
    if (post.getLikes() != null) {
        for (UserProfile user : post.getLikes()) {
            likes.add(user.getName());
        }
    }
    
    return ReadPostDto.builder()
            .id(post.getId())
            .userProfileId(post.getUserProfileId())
            .userProfileName(userProfileName)
            .imageUrl(post.getImageUrl())
            .caption(post.getCaption())
            .createdAt(post.getCreatedAt())
            .likes(likes)
            .likeCount(likes.size())
            .timeAgo(timeAgo)
            .build();
}

}
