package io.tarissa.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.repository.PostRepository;
import io.tarissa.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.post.*;

@Service
public class PostRestServiceImpl implements PostRestService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public List<PostResponseDTO> getAllPosts() {
        List<Post> posts = postRepository.findAll();
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserid(UUID userId) {
        List<Post> posts = postRepository.findByUserProfileId(userId);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByDate(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUseridAndDate(UUID userId, String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByUserProfileIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponseDTO getPostById(UUID id) {
        return postRepository.findById(id)
                .map(this::mapToPostResponseDTO)
                .orElse(null);
    }

    @Override
    public PostResponseDTO createPost(CreatePostRequestDTO request) {
        var user = userProfileRepository.findById(request.getUserProfileId()).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("User with id " + request.getUserProfileId() + " not found");
        }

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(request.getUserProfileId())
                .userProfile(user)
                .imageUrl(request.getImageUrl())
                .caption(request.getCaption())
                .build();
        post = postRepository.save(post);
        return mapToPostResponseDTO(post);
    }

    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDTO request) {
        var post = postRepository.findById(request.getId()).orElse(null);
        if (post == null) {
            throw new IllegalArgumentException("Post with id " + request.getId() + " not found");
        }
        if (request.getUserProfileId() != null) {
            var newUser = userProfileRepository.findById(request.getUserProfileId()).orElse(null);
            if (newUser == null) {
                throw new IllegalArgumentException("User with id " + request.getUserProfileId() + " not found");
            }
            post.setUserProfileId(request.getUserProfileId());
            post.setUserProfile(newUser);
        }
        if (request.getImageUrl() != null) post.setImageUrl(request.getImageUrl());
        if (request.getCaption() != null) post.setCaption(request.getCaption());
        post = postRepository.save(post);
        return mapToPostResponseDTO(post);
    }

    @Override
    public void deletePost(DeletePostRequestDTO request) {
        var post = postRepository.findById(request.getId()).orElse(null);
        if (post == null) {
            throw new IllegalArgumentException("Post with id " + request.getId() + " not found");
        }
        postRepository.delete(post);
    }

    @Override
    public PostResponseDTO likePost(LikePostRequestDTO request) {
        var post = postRepository.findById(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("Post with id " + request.getId() + " not found"));

        var user = userProfileRepository.findById(request.getUserProfileId())
                .orElseThrow(() -> new IllegalArgumentException("User with id " + request.getUserProfileId() + " not found"));

        List<UserProfile> likes = post.getLikes();
        if (likes == null) likes = new ArrayList<>();

        boolean alreadyLiked = likes.stream().anyMatch(u -> u.getId().equals(user.getId()));
        if (alreadyLiked) {
            likes.removeIf(u -> u.getId().equals(user.getId()));
        } else {
            likes.add(user);
        }

        post.setLikes(likes);
        postRepository.save(post);

        return mapToPostResponseDTO(post);
    }


    private PostResponseDTO mapToPostResponseDTO(Post post) {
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

        // ✅ Convert the list of UserProfile objects into list of user names (or IDs)
        List<String> likes = new ArrayList<>();
        if (post.getLikes() != null) {
            likes = post.getLikes().stream()
                    .map(UserProfile::getName) // or getId().toString() if you prefer UUIDs
                    .collect(Collectors.toList());
        }

        return PostResponseDTO.builder()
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