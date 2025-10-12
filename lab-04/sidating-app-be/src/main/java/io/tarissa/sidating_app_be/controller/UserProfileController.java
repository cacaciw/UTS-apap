package io.tarissa.sidating_app_be.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import io.tarissa.sidating_app_be.model.UserProfile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.tarissa.sidating_app_be.service.UserProfileService;
import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;


@Controller
@RequestMapping("/profile")

public class UserProfileController {
    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllUserProfiles(Model model, @RequestParam(name = "search", required = false) String search) {
        List<ReadUserProfileDto> userProfileList = (search == null || search.trim().isEmpty())
                ? userProfileService.getAllUserProfilesAsDto()
                : userProfileService.searchUserProfilesByName(search);
        model.addAttribute("userProfiles", userProfileList);
        model.addAttribute("search", search);
        return "profile/view-all"; 
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        
        if (userProfile == null){
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("userProfile", userProfile);
        return "profile/detail";
    }

    @GetMapping("/create")
    public String formProfile (Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", new CreateUserDto());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@Valid @ModelAttribute("userProfile") CreateUserDto createUserDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "profile/form";
        }
        UserProfile createdProfile = userProfileService.createUserProfile(createUserDto);
        redirectAttributes.addFlashAttribute("successMessage", "Successfully create new profile with ID " + createdProfile.getId());
        return "redirect:/profile";
    }
        

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        
        if (userProfile == null){
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        UpdateUserDto dto = UpdateUserDto.builder()
            .id(userProfile.getId())
            .name(userProfile.getName())
            .nickname(userProfile.getNickname())
            .birthdate(userProfile.getBirthdate())
            .hobbies(userProfile.getHobbies())
            .gender(userProfile.getGender())
            .location(userProfile.getLocation())
            .bio(userProfile.getBio())
            .email(userProfile.getEmail())
            .phoneNumber(userProfile.getPhoneNumber())
            .interests(userProfile.getInterests())
            .isActive(userProfile.isActive())
            .build();

        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", dto);
        model.addAttribute("profileId", id);
        return "profile/form";
    }

    @PutMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id,
                                @Valid @ModelAttribute("userProfile") UpdateUserDto updateUserDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("profileId", id);
            return "profile/form";
        }
        UserProfile userProfile = userProfileService.updateUserProfile(updateUserDto);

        if (userProfile == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Profile with ID " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully updated profile with ID " + id);
        }
        return "redirect:/profile";

    }

    @DeleteMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        UserProfile removed = userProfileService.deleteUserProfile(id);

        if (removed == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Profile with ID " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully deleted profile with ID " + id);
            
        }
        return "redirect:/profile";
    }

    @GetMapping("/match")
    public String matchForm(Model model) {
        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("score", null);
        model.addAttribute("message", null);
        model.addAttribute("imageUrl", null);
        return "profile/match";
    }

    @PostMapping("/match")
    public String calculateMatch(@RequestParam UUID user1,
                                 @RequestParam UUID user2,
                                 Model model) {
        UserProfile userA = userProfileService.getUserProfile(user1);
        UserProfile userB = userProfileService.getUserProfile(user2);

        if (userA == null || userB == null) {
            model.addAttribute("errorMessage", "Please select two valid users.");
            return matchForm(model);
        }

        int score = userProfileService.calculateLoveMatchScore(userA.getGender(), userB.getGender());
        String message;
        String imageUrl;
        if (score <= 50) {
            message = "Sebatas Teman";
            imageUrl = "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            message = "Teman Sejati";
            imageUrl = "https://pbs.twimq.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            message = "Cocok";
            imageUrl = "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            message = "Cinta Abadi";
            imageUrl = "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        }

        model.addAttribute("userProfiles", userProfileService.getAllUserProfiles());
        model.addAttribute("score", score);
        model.addAttribute("message", message);
        model.addAttribute("imageUrl", imageUrl);
        model.addAttribute("selected1", user1);
        model.addAttribute("selected2", user2);
        return "profile/match";
    }
}
