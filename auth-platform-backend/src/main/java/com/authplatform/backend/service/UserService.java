package com.authplatform.backend.service;

import com.authplatform.backend.dto.request.UpdateUserProfileRequest;
import com.authplatform.backend.dto.response.UserProfileResponse;
import org.springframework.stereotype.Service;

@Service
public interface UserService {

    UserProfileResponse getUserProfile();

    UserProfileResponse updateProfile(UpdateUserProfileRequest userProfileRequest);
}
