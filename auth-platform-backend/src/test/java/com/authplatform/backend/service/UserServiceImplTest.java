package com.authplatform.backend.service;

import com.authplatform.backend.dto.response.UserProfileResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.exception.UserAlreadyExistsException;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.service.impl.UserServiceImpl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("User Service Implementation Unit Tests")
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Nested
    @DisplayName("getUserProfile() Tests")
    class GetUserProfile {

        private static final String EMAIL = "test@example.com";

        @BeforeEach
        @DisplayName("Clear security context before each test")
        void setUp() {
            SecurityContextHolder.clearContext();
        }

        @AfterEach
        @DisplayName("Clear security context after each test")
        void tearDown() {
            SecurityContextHolder.clearContext();
        }

        @Test
        @DisplayName("Should return user profile when authenticated user exists")
        void shouldReturnUserProfileWhenAuthenticatedUserExists() {

            // Arrange
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(EMAIL, null);

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            User user = new User();

            UserProfileResponse expectedResponse =
                    mock(UserProfileResponse.class);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            when(userMapper.toProfileResponse(user))
                    .thenReturn(expectedResponse);

            // Act
            UserProfileResponse actualResponse =
                    userService.getUserProfile();

            // Assert
            assertNotNull(actualResponse);
            assertSame(expectedResponse, actualResponse);

            verify(userRepository).findByEmail(EMAIL);
            verify(userMapper).toProfileResponse(user);
            verifyNoMoreInteractions(userRepository, userMapper);
        }

        @Test
        @DisplayName("Should throw exception when authentication is null")
        void shouldThrowExceptionWhenAuthenticationIsNull() {

            // Arrange
            SecurityContextHolder.clearContext();

            // Act & Assert
            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> userService.getUserProfile()
            );

            verifyNoInteractions(userRepository, userMapper);
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {

            // Arrange
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(EMAIL, null);

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(
                    UserNotFoundException.class,
                    () -> userService.getUserProfile()
            );

            verify(userRepository).findByEmail(EMAIL);
            verifyNoInteractions(userMapper);
        }

        @Test
        @DisplayName("Should fetch user using authenticated user's email")
        void shouldFetchUserUsingAuthenticatedUserEmail() {

            // Arrange
            String authenticatedEmail = "karan@example.com";

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            authenticatedEmail, null
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            User user = new User();

            UserProfileResponse expectedResponse =
                    mock(UserProfileResponse.class);

            when(userRepository.findByEmail(authenticatedEmail))
                    .thenReturn(Optional.of(user));

            when(userMapper.toProfileResponse(user))
                    .thenReturn(expectedResponse);

            // Act
            UserProfileResponse actualResponse =
                    userService.getUserProfile();

            // Assert
            assertSame(expectedResponse, actualResponse);

            verify(userRepository)
                    .findByEmail(authenticatedEmail);

            verify(userMapper).toProfileResponse(user);
        }
    }
}
