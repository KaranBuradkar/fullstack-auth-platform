package com.authplatform.backend.phone.service.impl;

import com.authplatform.backend.common.exception.OtpVerificationException;
import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.dto.request.PhoneOtpVerifyRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserOTP;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.phone.service.SmsOtpService;
import com.authplatform.backend.phone.service.SmsService;
import com.authplatform.backend.repository.UserOtpRepository;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import com.authplatform.backend.security.otp.OtpEncoder;
import com.authplatform.backend.security.otp.OtpGenerator;
import com.authplatform.backend.security.otp.OtpProperties;
import com.authplatform.backend.security.otp.OtpPurpose;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class SmsOtpServiceImpl implements SmsOtpService {

    private static final Logger log = LoggerFactory.getLogger(SmsOtpServiceImpl.class);
    private final UserRepository userRepository;
    private final UserOtpRepository userOtpRepository;
    private final UserTokenRepository userTokenRepository;
    private final OtpGenerator otpGenerator;
    private final OtpEncoder otpEncoder;
    private final OtpProperties otpProperties;
    private final SmsService smsService;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public SmsOtpServiceImpl(
            UserRepository userRepository,
            UserOtpRepository userOtpRepository,
            UserTokenRepository userTokenRepository,
            OtpGenerator otpGenerator,
            OtpEncoder otpEncoder,
            OtpProperties otpProperties,
            SmsService smsService,
            JwtService jwtService,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userOtpRepository = userOtpRepository;
        this.userTokenRepository = userTokenRepository;
        this.otpGenerator = otpGenerator;
        this.otpEncoder = otpEncoder;
        this.otpProperties = otpProperties;
        this.smsService = smsService;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    @Override
    public void sendVerificationOtp(String phoneNumber) {

        // Fetch user by phoneNumber
        User user = userRepository
                .findByPhoneNumber(phoneNumber)
                .orElseThrow(UserNotFoundException::new);

        // generate otp
        final String otp = otpGenerator.generateOtp();

        // Get User otp
        UserOTP verificationOtp = userOtpRepository
                .findFirstByUserAndOtpPurpose(user, OtpPurpose.PHONE_NUMBER_VERIFICATION)
                .orElse(null);

        if (verificationOtp == null) {
            verificationOtp = UserOTP.of(
                    user,
                    otpEncoder.encode(OtpPurpose.PHONE_NUMBER_VERIFICATION, otp),
                    0,
                    otpProperties.maxAttempts(),
                    OtpPurpose.PHONE_NUMBER_VERIFICATION,
                    Instant.now().plusSeconds(
                            otpGenerator.getOtpExpiration())
            );
        }

        // Update user otp
        verificationOtp.setHashedOtp(
                otpEncoder.encode(
                        OtpPurpose.PHONE_NUMBER_VERIFICATION,
                        otp
                )
        );
        verificationOtp.setAttempt(0);
        verificationOtp.setExpiresAt(
                Instant.now().plusSeconds(
                        otpGenerator.getOtpExpiration())
        );

        userOtpRepository.save(verificationOtp);

        // Send SMS by SmsService
        smsService.sentOtp(
                user.getPhoneNumber(),
                otp
        );
    }

    @Transactional
    @Override
    public AuthResponse verifyVerificationOtp(PhoneOtpVerifyRequest request) {
        // 1. Fetch User by user phone number
        User user = userRepository
                .findByPhoneNumber(request.phoneNumber())
                .orElseThrow(UserNotFoundException::new);

        // 2. Fetch UserOTP
        UserOTP verificationOtp = userOtpRepository
                .findFirstByUserAndOtpPurpose(user, OtpPurpose.PHONE_NUMBER_VERIFICATION)
                .orElseThrow(OtpVerificationException::new);

        // 3. Check verify attempt limit
        if(verificationOtp.getAttempt() >= verificationOtp.getMaxAttempt()) {
            throw new OtpVerificationException(ApiErrorCode.OTP_RATE_LIMIT_EXCEEDED);
        }

        // Increment attempt
        verificationOtp.setAttempt(verificationOtp.getAttempt() + 1);

        // Check otp is expired
        if(verificationOtp.getExpiresAt().isBefore((Instant.now()))) {
            throw new OtpVerificationException(ApiErrorCode.OTP_EXPIRED);
        }

        // Check otp is equal to request.otp
        boolean valid = otpEncoder.matches(
                OtpPurpose.PHONE_NUMBER_VERIFICATION,
                request.otp(),
                verificationOtp.getHashedOtp()
        );
        if(!valid) {
            log.info("Invalid phone verification OTP");
            throw new OtpVerificationException(ApiErrorCode.INVALID_OTP);
        }

        // Update previous user data
        user.setPhoneVerified(true);

        User savedUser = userRepository.save(user);
        userOtpRepository.delete(verificationOtp);

        // 4. Generate authentication tokens
        String accessToken = jwtService.generateAccessToken(savedUser);
        String refreshToken = jwtService.generateNewRefreshToken(savedUser);
        Date expiry = jwtService.getExpiry(refreshToken);

        // 5. Fetch or Create user token to store record of refresh token
        UserToken userToken = userTokenRepository
                .findByUser(savedUser)
                .orElse(new UserToken());

        userToken.setRefreshToken(refreshToken);
        userToken.setUser(savedUser);
        userToken.setExpiryIn(expiry.toInstant());

        UserToken savedUserToken = userTokenRepository
                .save(userToken);

        // 6. map to dto and return it
        return userMapper.toResponse(
                savedUser, accessToken,
                savedUserToken.getRefreshToken(),
                savedUserToken.getExpiryIn()
        );
    }
}
