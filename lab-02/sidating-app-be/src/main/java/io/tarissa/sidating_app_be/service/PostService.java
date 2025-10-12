package io.tarissa.sidating_app_be.service;

import java.util.UUID;
import java.util.List;

import io.tarissa.sidating_app_be.model.Posts;

public interface PostService {
    Posts createPost(Posts post);
    List<Posts> getAllPosts(UUID userId, String sort);
    Posts getPost(UUID id);  
    Posts updatePost(Posts post);
    Posts deletePost(UUID id);
    Posts likePost(UUID postId, UUID userId);
    
} 