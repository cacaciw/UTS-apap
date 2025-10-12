package io.tarissa.sidating_app_be.controller;

import java.util.List;
import java.util.UUID;

import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.service.UserProfileService;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllProfile(@RequestParam(required = false) String search, Model model) {
        List<ReadUserProfileDto> userProfilesList = userProfileService.searchUserProfilesByName(search);
        model.addAttribute("userProfiles", userProfilesList);
        model.addAttribute("searchTerm", search != null ? search : "");
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);

        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("userProfile", userProfile);
        return "profile/detail";
    }

    @GetMapping("/create")
    public String formProfile(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", new CreateUserDto());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@Valid @ModelAttribute CreateUserDto createUserDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("userProfile", createUserDto);
            return "profile/form";
        }
        
        UserProfile createdProfile = userProfileService.createUserProfile(createUserDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully create new profile with ID " + createdProfile.getId());
        return "redirect:/profile";
    }

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);

        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        UpdateUserDto updateUserDto = UpdateUserDto.builder()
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
        model.addAttribute("userProfile", updateUserDto);
        model.addAttribute("profileId", id);

        return "profile/form";
    }

    @PutMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id,
                                @Valid @ModelAttribute UpdateUserDto updateUserDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (!id.equals(updateUserDto.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mismatched ID");
            return "redirect:/profile";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("userProfile", updateUserDto);
            model.addAttribute("profileId", id);
            return "profile/form";
        }

        UserProfile userProfile = userProfileService.updateUserProfile(updateUserDto);
        if (userProfile == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully update profile with ID " + id);
        }
        return "redirect:/profile";
    }
        

    @GetMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        UserProfile removed = userProfileService.deleteProfile(id);

        if (removed != null) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully delete profile with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID " + id + " not found.");
        }

        return "redirect:/profile";
    }

    @GetMapping("/match")
    public String matchForm(Model model) {
        List<UserProfile> users = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", users);
        return "profile/match-form";
    }

    @PostMapping("/match")
    public String matchResult(@RequestParam UUID user1,
                            @RequestParam UUID user2,
                            Model model) {
        List<UserProfile> users = userProfileService.getAllUserProfile();
        int score = userProfileService.getRandomMatchScore(user1, user2);
        String message = userProfileService.getMatchMessage(score);
        String imageUrl = userProfileService.getMatchImage(score);

        model.addAttribute("userProfiles", users);
        model.addAttribute("selectedUser1", user1);
        model.addAttribute("selectedUser2", user2);
        model.addAttribute("score", score);
        model.addAttribute("message", message);
        model.addAttribute("imageUrl", imageUrl);
        return "profile/match-form";
    }
}
