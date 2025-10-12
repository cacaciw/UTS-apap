package io.tarissa.sidating_app_be.controller;

import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.service.PostService;
import io.tarissa.sidating_app_be.service.UserProfileService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;


@Controller
@RequestMapping("/posts")
public class PostsController {
    @Autowired
    private PostService postService;

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String viewAllPosts(@RequestParam(required = false) UUID userId,
                              @RequestParam(defaultValue = "desc") String sort, 
                              Model model) {
        List<ReadPostDto> filteredPost = postService.getAllPostsAsDto(userId, sort);

        model.addAttribute("posts", filteredPost);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("selectedUser", userId);
        model.addAttribute("selectedSort", sort);

        return "posts/view-all"; 
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable UUID id, Model model){
        Post post = postService.getPost(id);

        if (post == null){
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", post);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("isEdit", false);
        return "posts/detail";
    }

    @GetMapping("/create")
    public String createPostForm (Model model){
        model.addAttribute("post", new Post());
        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("isEdit", false);
        return "posts/form";
    }

    @PostMapping("/create")
    public String createPost (@Valid @ModelAttribute("post") CreatePostDto createPostDto,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes){
        if (bindingResult.hasErrors()) {
            model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
            model.addAttribute("isEdit", false);
            return "posts/form";
        }

        Post newPost = postService.createPost(createPostDto);
        if(newPost == null){
            redirectAttributes.addFlashAttribute("message", "Failed create new post");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("message" , "Successfully create new post");
        return "redirect:/posts";

    }

    @GetMapping("/update/{id}")
    public String updatePostFrom (@PathVariable UUID id, Model model){
        Post post = postService.getPost(id);

        if (post == null){
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", post);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("isEdit", true);
        return "posts/form";
    }

    @PutMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id,
                             @Valid @ModelAttribute("post") UpdatePostDto updatePostDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes){ 
        if (bindingResult.hasErrors()) {
            model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
            model.addAttribute("isEdit", true);
            return "posts/form";
        }

        Post updatedPost = postService.updatePost(updatePostDto);

        if (updatedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Successfully updated post with ID " + id);
        return "redirect:/posts";
    }

    @DeleteMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes){
        Post removedPost = postService.deletePost(id); 
        if (removedPost != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully deleted post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found");
        }
        return "redirect:/posts";

    }

    @PostMapping("/{id}/like")
    public String likePost(@PathVariable UUID id, @RequestParam UUID userId, RedirectAttributes redirectAttributes){ 
        Post likedPost = postService.likePost(id, userId);
        if (likedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to like the post.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Post liked!");
        }
        
        return "redirect:/posts/" + id;
    }
    
}