package io.tarissa.sidating_app_be.service;

import java.util.UUID;
import java.util.List;

import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;


public interface PostService {
    Post createPost(CreatePostDto createPostDto);
    List<Post> getAllPosts(UUID userId, String sort);
    Post getPost(UUID id);  
    Post updatePost(UpdatePostDto updatePostDto);
    Post deletePost(UUID id);
    Post likePost(UUID postId, UUID userId);
    List<ReadPostDto> getAllPostsAsDto(UUID userId, String sort);
    ReadPostDto getPostAsDto(UUID id);
    
} 