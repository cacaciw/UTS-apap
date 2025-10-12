package io.tarissa.sidating_app_be.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.stereotype.Service;
import io.tarissa.sidating_app_be.model.Posts;
import io.tarissa.sidating_app_be.model.UserProfile;

@Service

public class PostServiceImpl implements PostService {
    private final UserProfileService userProfileService;

    public PostServiceImpl(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    private final List<Posts> postDB = new ArrayList<>();

    @Override
    public Posts createPost(Posts post) {
        Optional<UserProfile> optionalUserProfile = userProfileService.getAllUserProfiles().stream()
                .filter(user -> user.getId().equals(post.getUserProfileId()))
                .findFirst();

        if (optionalUserProfile.isEmpty()) {
            return null; 
        }
        
        post.setId(UUID.randomUUID());
        post.setCreatedAt(LocalDateTime.now());
        post.setUserProfile(optionalUserProfile.get());
        
        postDB.add(post);
        return post;
    }

    @Override
    public List<Posts> getAllPosts(UUID userId, String sort) {
        List<Posts> filteredPosts = new ArrayList<>(postDB);
        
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
    public Posts getPost(UUID id) {
        for (Posts post : postDB) {
            if (id.equals(post.getId())) {
                return post;
            }
        }
        return null;
    }

    @Override
    public Posts updatePost(Posts updatedPost) {
        for (int i = 0; i < postDB.size(); i++) {
            if (updatedPost.getId().equals(postDB.get(i).getId())) {
                Optional<UserProfile> optionalUserProfile = userProfileService.getAllUserProfiles().stream()
                        .filter(user -> user.getId().equals(updatedPost.getUserProfileId()))
                        .findFirst();

                if (optionalUserProfile.isEmpty()) {
                    return null;
                }
            updatedPost.setUserProfile(optionalUserProfile.get());
            updatedPost.setCreatedAt(postDB.get(i).getCreatedAt());
            postDB.set(i, updatedPost);
            return updatedPost;
            }
        }
        return null;
    }

    @Override
    public Posts deletePost(UUID id) {
        for (Posts post : postDB) {
            if (id.equals(post.getId())) {
                Posts deletedPost = post;
                postDB.remove(post);
                return deletedPost; 
            }
        }
        return null;
        
    }

    @Override
    public Posts likePost(UUID postId, UUID userId) {
        Posts post = getPost(postId);
        if (post == null) {
            return null; 
        }

        UserProfile user = userProfileService.getUserProfile(userId);
        if (user == null) {
            return null;
        }

        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }

        boolean alreadyLiked = post.getLikes().stream()
                .anyMatch(u -> u.getId().equals(userId));
        if (!alreadyLiked) {
            post.getLikes().add(user);
        }else{
            post.getLikes().removeIf(u -> u.getId().equals(userId));
        }

        return post;
    }

}

