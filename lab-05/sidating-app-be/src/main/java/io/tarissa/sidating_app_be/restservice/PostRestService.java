package io.tarissa.sidating_app_be.restservice;

import io.tarissa.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.post.PostResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PostRestService {

    List<PostResponseDTO> getAllPosts();

    List<PostResponseDTO> getPostByUserid(UUID userId);

    List<PostResponseDTO> getPostByDate(String dateString);

    List<PostResponseDTO> getPostByUseridAndDate(UUID userId, String dateString);

    PostResponseDTO getPostById(UUID id);
    
    PostResponseDTO createPost(CreatePostRequestDTO createPostRequestDTO);
    
    PostResponseDTO updatePost(UpdatePostRequestDTO updatePostRequestDTO);
    
    void deletePost(DeletePostRequestDTO deletePostRequestDTO);
    
    PostResponseDTO likePost(LikePostRequestDTO likePostRequestDTO);
}