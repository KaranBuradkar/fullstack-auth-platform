package com.authplatform.backend.phone.service.impl;

import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.dto.request.PhoneRegisterRequest;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.enums.AuthProvider;
import com.authplatform.backend.exception.UserAlreadyExistsException;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.phone.service.PhoneOtpService;
import com.authplatform.backend.repository.UserOtpRepository;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import com.authplatform.backend.security.otp.OtpEncoder;
import com.authplatform.backend.service.OtpService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PhoneOtpServiceImpl implements PhoneOtpService {

    private static final Logger log = LoggerFactory.getLogger(PhoneOtpServiceImpl.class);
    private final UserRepository userRepository;
    private final UserOtpRepository userOtpRepository;
    private final OtpEncoder otpEncoder;
    private final UserMapper userMapper;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;
    private final OtpService otpService;

    public PhoneOtpServiceImpl(
            UserRepository userRepository,
            UserOtpRepository userOtpRepository,
            OtpEncoder otpEncoder,
            UserMapper userMapper,
            UserTokenRepository userTokenRepository,
            JwtService jwtService, OtpService otpService
    ) {
        this.userRepository = userRepository;
        this.userOtpRepository = userOtpRepository;
        this.otpEncoder = otpEncoder;
        this.userMapper = userMapper;
        this.userTokenRepository = userTokenRepository;
        this.jwtService = jwtService;
        this.otpService = otpService;
    }

    @Transactional
    @Override
    public void createAccount(PhoneRegisterRequest request) {

        // 1. Fetch user
        User user = userRepository
                .findByPhoneNumber(request.phoneNumber())
                .orElse(null);

        // 2. validate no user exists with the same phone number
        if (user != null) {
            log.warn("An account with this phone number already exists");
            throw new UserAlreadyExistsException(ApiErrorCode.PHONE_ALREADY_EXISTS);
        }

        // 3. Create new User entity
        user = User.of(
                request.fullName(),
                null,
                request.phoneNumber(),
                null,
                AuthProvider.LOCAL
        );
        User savedUser = userRepository.save(user);
        otpService.sendPhoneVerificationOtp(savedUser.getPhoneNumber());
    }
}
