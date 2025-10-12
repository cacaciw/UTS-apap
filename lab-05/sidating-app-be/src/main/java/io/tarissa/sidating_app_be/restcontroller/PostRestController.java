package io.tarissa.sidating_app_be.restcontroller;

import io.tarissa.sidating_app_be.restdto.response.BaseResponseDTO;
import io.tarissa.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.tarissa.sidating_app_be.restdto.response.post.*;

import io.tarissa.sidating_app_be.restservice.PostRestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
public class PostRestController {
    @Autowired
    private PostRestService postRestService;

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> getAllPost(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String date
            ) {
        var baseResponseDTO = new BaseResponseDTO<List<PostResponseDTO>>();

        List<PostResponseDTO> posts;

        if (userId != null && date != null) {
            posts = postRestService.getPostByUseridAndDate(userId, date);
        }

        else if (userId != null) {
            posts = postRestService.getPostByUserid(userId);
        }

        else if (date != null) {
            posts = postRestService.getPostByDate(date);
        }

        else {
            posts = postRestService.getAllPosts();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(posts);
        baseResponseDTO.setMessage("Posts retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> getPostDetail(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();
        var post = postRestService.getPostById(id);
        if (post == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Post with id " + id + " not found");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Post retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(post);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> createPost(
            @Valid @RequestBody CreatePostRequestDTO request,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        try {
            var post = postRestService.createPost(request);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post created successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(post);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to create post: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> updatePost(
            @Valid @RequestBody UpdatePostRequestDTO request,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        try {
            var post = postRestService.updatePost(request);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(post);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to update post: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deletePost(
            @Valid @RequestBody DeletePostRequestDTO request,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<Void>();
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        try {
            postRestService.deletePost(request);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post with id " + request.getId() + " deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to delete post: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/like")
    public ResponseEntity<BaseResponseDTO<Void>> likePost(
            @Valid @RequestBody LikePostRequestDTO request,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<Void>();
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        try {
            postRestService.likePost(request);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post like successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Faield to like post: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}