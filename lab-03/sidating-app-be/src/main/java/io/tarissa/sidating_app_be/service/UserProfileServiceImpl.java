package io.tarissa.sidating_app_be.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Random;
import java.util.stream.Collectors;

import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;

import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.repository.UserProfileRepository;

@Service
public class UserProfileServiceImpl implements UserProfileService {
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public UserProfile createUserProfile(CreateUserDto dto) {
        UserProfile userProfile= UserProfile.builder()
                    .id(UUID.randomUUID())
                    .name(dto.getName())
                    .nickname(dto.getNickname())
                    .birthdate(dto.getBirthdate())
                    .hobbies(dto.getHobbies())
                    .gender(dto.getGender())
                    .location(dto.getLocation())
                    .bio(dto.getBio())
                    .email(dto.getEmail())
                    .phoneNumber(dto.getPhoneNumber())
                    .interests(dto.getInterests())
                    .isActive(true) 
                    .build();
        
        return userProfileRepository.save(userProfile);
    }

    @Override
    public List<UserProfile> getAllUserProfiles() {
        return userProfileRepository.findAllByDeletedAtIsNull();
    }

    @Override
    public UserProfile getUserProfile(UUID id) {
        return userProfileRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
    }

    @Override
    public UserProfile updateUserProfile(UpdateUserDto updateUserDto) {
        UserProfile userProfile= userProfileRepository.findByIdAndDeletedAtIsNull(updateUserDto.getId()).orElse(null);

        if (userProfile == null) return null; 
        userProfile= userProfile.toBuilder()
                    .id(updateUserDto.getId())
                    .name(updateUserDto.getName())
                    .nickname(updateUserDto.getNickname())
                    .birthdate(updateUserDto.getBirthdate())
                    .hobbies(updateUserDto.getHobbies())
                    .gender(updateUserDto.getGender())
                    .location(updateUserDto.getLocation())
                    .bio(updateUserDto.getBio())
                    .email(updateUserDto.getEmail())
                    .phoneNumber(updateUserDto.getPhoneNumber())
                    .interests(updateUserDto.getInterests())
                    .isActive(userProfile.isActive())
                    .build();
        
        return userProfileRepository.save(userProfile);
    }

    @Override
    public UserProfile deleteUserProfile(UUID id) {
        UserProfile userProfile= userProfileRepository.findByIdAndDeletedAtIsNull(id).orElse(null);

        if (userProfile == null) return null; 
        userProfile.setDeletedAt(LocalDateTime.now());
        return userProfileRepository.save(userProfile);
    }

    @Override
    public List<ReadUserProfileDto> getAllUserProfilesAsDto() {
        List<UserProfile> userProfiles = userProfileRepository.findAllByDeletedAtIsNull();
        return userProfiles.stream()
                .map(this::convertToReadDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadUserProfileDto getUserProfileAsDto(UUID id) {
        UserProfile userProfile = userProfileRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (userProfile == null) {
            return null;
        }
        return convertToReadDto(userProfile);
    }

    @Override
    public List<ReadUserProfileDto> searchUserProfilesByName(String search) {
        if (search == null || search.trim().isEmpty()) {
            return getAllUserProfilesAsDto();
        }
        List<UserProfile> results = userProfileRepository
            .findAllByDeletedAtIsNullAndNameContainingIgnoreCase(search.trim());
        return results.stream()
            .map(this::convertToReadDto)
            .collect(Collectors.toList());
    }

    private ReadUserProfileDto convertToReadDto(UserProfile userProfile) {
        int age = calculateAge(userProfile.getBirthdate());
        String ageGroup = calculateAgeGroup(age);

        return ReadUserProfileDto.builder()
                .id(userProfile.getId())
                .name(userProfile.getName())
                .nickname(userProfile.getNickname())
                .birthdate(userProfile.getBirthdate())
                .age(age)
                .ageGroup(ageGroup)
                .hobbies(userProfile.getHobbies())
                .gender(userProfile.getGender())
                .location(userProfile.getLocation())
                .bio(userProfile.getBio())
                .email(userProfile.getEmail())
                .phoneNumber(userProfile.getPhoneNumber())
                .interests(userProfile.getInterests())
                .createdAt(userProfile.getCreatedAt())
                .updatedAt(userProfile.getUpdatedAt())
                .isActive(userProfile.isActive())
                .build();
    }

    private int calculateAge(LocalDate birthdate) {
        if (birthdate == null) {
            return 0;
        }
        return Period.between(birthdate, LocalDate.now()).getYears();
    }

    private String calculateAgeGroup(int age) {
        if (age >= 18 && age <= 25) {
            return "18-25";
        } else if (age >= 26 && age <= 35) {
            return "26-35";
        } else if (age >= 36 && age <= 45) {
            return "36-45";
        } else if (age > 45) {
            return "45+";
        } else {
            return "Under 18";
        }
    }

    @Override
    public int calculateLoveMatchScore(String gender1, String gender2) {
        Random random = new Random();
        String g1 = gender1 == null ? "" : gender1.trim();
        String g2 = gender2 == null ? "" : gender2.trim();
        boolean bothKnown = !g1.isEmpty() && !g2.isEmpty();
        boolean sameGender = bothKnown && g1.equalsIgnoreCase(g2);
        if (sameGender) {
            return random.nextInt(50);
        }
        return 50 + random.nextInt(51);
    }
}
