package com.authplatform.backend.repository;

import com.authplatform.backend.entity.UserOTP;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.security.otp.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserOtpRepository extends JpaRepository<UserOTP, Long> {

    Optional<UserOTP> findFirstByUserAndOtpPurpose(User user, OtpPurpose otpPurpose);

    Optional<UserOTP> findFirstByUserEmail(@NotBlank String email);

    void deleteAllByUserEmail(@NotBlank String email);

    void deleteAllByUserPhoneNumber(String phoneNumber);
}
