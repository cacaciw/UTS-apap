package io.tarissa.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.tarissa.sidating_app_be.dto.user.UpdateUserDto;
import io.tarissa.sidating_app_be.dto.user.CreateUserDto;
import io.tarissa.sidating_app_be.model.UserProfile;
import io.tarissa.sidating_app_be.dto.user.ReadUserProfileDto;

public interface UserProfileService {
    UserProfile createUserProfile(CreateUserDto createUserDto);
    List<UserProfile> getAllUserProfiles();
    UserProfile getUserProfile(UUID id);  
    UserProfile updateUserProfile(UpdateUserDto updateUserDto);
    UserProfile deleteUserProfile(UUID id);

    int calculateLoveMatchScore(String userId1, String userId2);
    List<ReadUserProfileDto> getAllUserProfilesAsDto();
    ReadUserProfileDto getUserProfileAsDto(UUID id);
    //String getMatchMessage (int score);
    //String getMatchImage (int score);
    List<ReadUserProfileDto> searchUserProfilesByName(String search);
}
