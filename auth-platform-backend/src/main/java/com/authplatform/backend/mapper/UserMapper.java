package com.authplatform.backend.mapper;

import com.authplatform.backend.dto.request.RegisterRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.dto.response.UserProfileResponse;
import com.authplatform.backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.Instant;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(source = "request.email", target = "email")
    User toEntity(RegisterRequest request);

    @Mapping(source = "accessToken", target = "accessToken")
    @Mapping(source = "refreshToken", target = "refreshToken")
    @Mapping(source = "expiryDate", target = "expirationIn")
    AuthResponse toResponse(User user, String accessToken, String refreshToken, Instant expiryDate);

    UserProfileResponse toProfileResponse(User user);
}
