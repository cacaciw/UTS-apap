package io.tarissa.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.model.Post;

public interface PostService {

    Post createPost(CreatePostDto createPostDto);

    List<Post> getAllPost(UUID userId, String sort);

    List<ReadPostDto> getAllPostDto(UUID userId, String sort);

    Post getPost(UUID id);
    
    Post updatePost(UpdatePostDto updatePostDto);

    Post deletePost(UUID id);

    Post likePost(UUID postId, UUID userId);

}
