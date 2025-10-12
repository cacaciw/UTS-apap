package io.tarissa.sidating_app_be.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Random;

import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import io.tarissa.sidating_app_be.model.UserProfile;

@Service
public class UserProfileServiceImpl implements UserProfileService {
    private final List<UserProfile> userProfileDB = new ArrayList<>();

    @Override
    public UserProfile createUserProfile(UserProfile userProfile) {
        userProfile.setId(UUID.randomUUID());
        userProfile.setCreatedAt(LocalDate.now());
        userProfile.setUpdatedAt(LocalDate.now());
        userProfileDB.add(userProfile);
        return userProfile;
    }

    @Override
    public List<UserProfile> getAllUserProfiles() {
        return userProfileDB;  }

    @Override
    public UserProfile getUserProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                return userProfile;
            }
        }
        return null;
    }
    @Override
    public UserProfile updateUserProfile(UserProfile updatedUserProfile) {
        for (int i = 0; i < userProfileDB.size(); i++) {
            if (userProfileDB.get(i).getId().equals(updatedUserProfile.getId())) {
                updatedUserProfile.setId(updatedUserProfile.getId());
                updatedUserProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
                updatedUserProfile.setUpdatedAt(LocalDate.now());
                userProfileDB.set(i, updatedUserProfile);
                return updatedUserProfile;
            }
        }
        return null;
    }

    @Override
    public UserProfile deleteUserProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                UserProfile deletedUserProfile = userProfile;
                userProfileDB.remove(userProfile);
                return deletedUserProfile;
            }
        }
        return null;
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
