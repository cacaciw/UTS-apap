package io.tarissa.sidating_app_be.controller;

import io.tarissa.sidating_app_be.dto.post.CreatePostDto;
import io.tarissa.sidating_app_be.dto.post.ReadPostDto;
import io.tarissa.sidating_app_be.dto.post.UpdatePostDto;
import io.tarissa.sidating_app_be.model.Post;
import io.tarissa.sidating_app_be.service.PostService;
import io.tarissa.sidating_app_be.service.UserProfileService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/posts")
public class PostController {
    
    @Autowired
    private PostService postService;

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String viewAllPosts(
            @RequestParam(required = false) UUID userId,
            @RequestParam(defaultValue = "desc") String sort,
            Model model) {

        List<ReadPostDto> filteredPosts = postService.getAllPostDto(userId, sort);

        model.addAttribute("posts", filteredPosts);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("selectedUser", userId != null ? userId : "");
        model.addAttribute("selectedSort", sort);

        return "posts/view-all";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable UUID id, Model model) {
        Post post = postService.getPost(id);
        if (post == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", post);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        return "posts/detail";
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("post", new CreatePostDto());
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("isEdit", false);
        return "posts/form";
    }

    @PostMapping("/create")
    public String createPost(@Valid @ModelAttribute CreatePostDto createPostDto,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed. Please check your input.");
            redirectAttributes.addFlashAttribute("bindingResult", bindingResult);
            return "redirect:/posts/create";
        }

        Post newPost = postService.createPost(createPostDto);
        if (newPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create new post");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Successfully create new post");
        return "redirect:/posts";
    }

    @GetMapping("/update/{id}")
    public String updatePostForm(@PathVariable UUID id, Model model) {
        Post post = postService.getPost(id);

        if (post == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", post);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("postId", id);
        model.addAttribute("isEdit", true);

        return "posts/form";
    }

    @PutMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id,
            @Valid @ModelAttribute UpdatePostDto updatePostDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (!id.equals(updatePostDto.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mismatched ID");
            return "redirect:/posts";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed. Please check your input.");
            redirectAttributes.addFlashAttribute("bindingResult", bindingResult);
            return "redirect:/posts/update/" + id;
        }

        Post updatedPost = postService.updatePost(updatePostDto);
        if (updatedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Post with ID " + id + " not found.");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully update post with ID " + id);
        return "redirect:/posts";
    }

    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        Post removedPost = postService.deletePost(id);

        if (removedPost != null) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully delete post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Post with ID " + id + " not found.");
        }

        return "redirect:/posts";
    }

    @PostMapping("/{id}/like")
    public String likePost(@PathVariable UUID id,
            @RequestParam UUID userId,
            RedirectAttributes redirectAttributes) {
        Post likedPost = postService.likePost(id, userId);
        if (likedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to like post.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Post liked!");
        }
        return "redirect:/posts/" + id;
    }
}
