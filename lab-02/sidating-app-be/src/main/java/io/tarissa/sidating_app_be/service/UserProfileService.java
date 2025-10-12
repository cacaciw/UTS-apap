package io.tarissa.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.tarissa.sidating_app_be.model.UserProfile;

public interface UserProfileService {
    UserProfile createUserProfile(UserProfile userProfile);
    List<UserProfile> getAllUserProfiles();
    UserProfile getUserProfile(UUID id);  
    UserProfile updateUserProfile(UserProfile userProfile);
    UserProfile deleteUserProfile(UUID id);

    int calculateLoveMatchScore(String gender1, String gender2);
}
