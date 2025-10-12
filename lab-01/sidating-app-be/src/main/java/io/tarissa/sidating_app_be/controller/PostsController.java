package io.tarissa.sidating_app_be.controller;

import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.model.Posts;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.Comparator;


@Controller
@RequestMapping("/posts")

public class PostsController {
    private final List<Posts> postsDB = new ArrayList<>();
    private final UserProfileController userProfileController;

    public PostsController(UserProfileController userProfileController) {
        this.userProfileController = userProfileController;
        UserProfile user1 = userProfileController.getAllUserProfiles().get(0);
        UserProfile user2 = userProfileController.getAllUserProfiles().get(1);


        postsDB.add(Posts.builder()
                .id(UUID.randomUUID())
                .userProfileId(user1.getId())
                .userProfile(user1)
                .imageUrl("https://example.com/image1.jpg")
                .caption("First post! #fff")
                .createdAt(LocalDate.now().minusDays(1))
                .build()
        );

        postsDB.add(Posts.builder()
                .id(UUID.randomUUID())
                .userProfileId(user2.getId())
                .userProfile(user2)
                .imageUrl("https://example.com/image1.jpg")
                .caption("Seconf post! #lfl")
                .createdAt(LocalDate.now())
                .build()
        );
    }

    public List<Posts> getAllPosts() {
        return postsDB;
    }

    @GetMapping
    public String getAllPosts(@RequestParam(required = false) UUID userId, 
                         @RequestParam(required = false, defaultValue = "newest") String order,
                         Model model) {

    List<Posts> filteredPosts = postsDB;
    if (userId != null) {
        filteredPosts = postsDB.stream()
            .filter(post -> {
                boolean matches = post.getUserProfileId().equals(userId);
                return matches;
            })
            .collect(Collectors.toList());
    }
    
    if ("oldest".equals(order)) {
        filteredPosts = filteredPosts.stream()
            .sorted(Comparator.comparing(Posts::getCreatedAt))
            .collect(Collectors.toList());
    } else { 
        filteredPosts = filteredPosts.stream()
            .sorted(Comparator.comparing(Posts::getCreatedAt).reversed())
            .collect(Collectors.toList());
    }
    
    model.addAttribute("posts", filteredPosts);
    model.addAttribute("users", this.userProfileController.getAllUserProfiles());
    model.addAttribute("selectedUserId", userId);
    model.addAttribute("selectedOrder", order);
    return "posts/view-all";
}

    @GetMapping("/{id}")
    public String getPostsById(@PathVariable UUID id, Model model) {
        Optional<Posts> postsOptional = postsDB.stream()
            .filter(posts  -> posts.getId().equals(id))
            .findFirst();

        if (postsOptional.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        } 

        model.addAttribute("post", postsOptional.get()); 
        return "posts/detail";
    }

    @GetMapping("/create")
    public String formPosts (Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("posts", new Posts());
        model.addAttribute("users", userProfileController.getAllUserProfiles());
        return "posts/form";
    }

    @PostMapping("/create")
    public String createPosts (@ModelAttribute Posts posts, RedirectAttributes redirectAttributes, Model model){
        if (posts.getUserProfileId() == null) {
            model.addAttribute("errorMessage", "Please select a user");
            model.addAttribute("isEdit", false);
            model.addAttribute("users", userProfileController.getAllUserProfiles());
            return "posts/form";
        }
        
        Optional<UserProfile> userOptional = userProfileController.getAllUserProfiles().stream()
            .filter(u -> u.getId().equals(posts.getUserProfileId()))
            .findFirst();
        
        if (!userOptional.isPresent()) {
            System.out.println("Available user IDs: " + 
                userProfileController.getAllUserProfiles().stream()
                    .map(u -> u.getId().toString())
                    .collect(Collectors.joining(", ")));
                    
            model.addAttribute("errorMessage", "Selected user not found. Please select a valid user.");
            model.addAttribute("isEdit", false);
            model.addAttribute("users", userProfileController.getAllUserProfiles());
            return "posts/form";
        }

        posts.setId(UUID.randomUUID());
        posts.setCreatedAt(LocalDate.now());
        posts.setUserProfile(userOptional.get());
        postsDB.add(posts);

        redirectAttributes.addFlashAttribute("successMessage", "Successfully created a new post");
        return "redirect:/posts";
    }

    @GetMapping("/update/{id}")
    public String formEditPost(@PathVariable UUID id, Model model) {
        Optional<Posts> postsOptional = postsDB.stream().filter(p -> p.getId().equals(id)).findFirst();
        if (postsOptional.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Posts with ID "+ id + " not found.");
            return "error/404";
        }
        model.addAttribute("isEdit", true);
        model.addAttribute("posts", postsOptional.get());
        model.addAttribute("postsId", id);
        model.addAttribute("users", this.userProfileController.getAllUserProfiles());
        return "posts/form";
    }
    
    @PutMapping("/update/{id}")
    public String updatePosts(@PathVariable UUID id,
                          @ModelAttribute("posts") Posts updatedPost,
                          @RequestParam("userProfileId") UUID selectedUserId,
                          RedirectAttributes redirectAttributes) {

    Optional<Posts> existingPostOpt = postsDB.stream().filter(p -> p.getId().equals(id)).findFirst();
    if (!existingPostOpt.isPresent()) {
        redirectAttributes.addFlashAttribute("errorMessage", "Post not found");
        return "redirect:/posts";
    }

    Posts existingPost = existingPostOpt.get();

    Optional<UserProfile> userOptional = userProfileController.getAllUserProfiles().stream()
        .filter(u -> u.getId().equals(selectedUserId))
        .findFirst();

    if (userOptional.isPresent()) {
        UserProfile newUser = userOptional.get();
        updatedPost.setUserProfile(newUser);
        updatedPost.setUserProfileId(newUser.getId());
    } else {
        updatedPost.setUserProfile(existingPost.getUserProfile());
        updatedPost.setUserProfileId(existingPost.getUserProfileId());
    }

    updatedPost.setId(id);
    updatedPost.setCreatedAt(existingPost.getCreatedAt());

    postsDB.set(postsDB.indexOf(existingPost), updatedPost);
    redirectAttributes.addFlashAttribute("successMessage", "Successfully updated post");
    return "redirect:/posts";
}

    @DeleteMapping("/delete/{id}")
        public String deletePosts(@PathVariable UUID id, RedirectAttributes redirectAttributes){
            System.out.println("Attempting to delete post with ID: " + id);
            System.out.println("Current posts in DB: " + 
                postsDB.stream()
                    .map(p -> p.getId().toString())
                    .collect(Collectors.joining(", ")));
                    
            boolean removed = postsDB.removeIf(posts -> posts.getId().equals(id));

            if(removed){
                redirectAttributes.addFlashAttribute("successMessage", "Successfully deleted post with ID "+ id);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Post with ID "+ id + " not found.");
            }

            return "redirect:/posts";
        }
}
