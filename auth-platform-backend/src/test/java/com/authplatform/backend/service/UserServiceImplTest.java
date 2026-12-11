package com.authplatform.backend.service;

import com.authplatform.backend.dto.request.UpdateUserProfileRequest;
import com.authplatform.backend.dto.response.UserProfileResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.exception.UserAlreadyExistsException;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.service.impl.UserServiceImpl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.context.TestSecurityContextHolder.setAuthentication;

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

    @Nested
    @DisplayName("Update User Profile Tests")
    class UpdateProfileTests {

        private final String email = "test@example.com";

        private User user;
        private UpdateUserProfileRequest request;
        private UserProfileResponse response;

        @BeforeEach
        void setUp() {
            SecurityContextHolder.clearContext();

            user = new User();
            user.setEmail(email);
            user.setFullName("Old Name");
            user.setProfilePictureUrl("old-image.png");

            response = mock(UserProfileResponse.class);

            Authentication authentication = new UsernamePasswordAuthenticationToken(email, "password");

            setAuthentication(authentication);
        }

        // 1. Both fields updated
        @Test
        @DisplayName("Should update both full name and profile picture URL successfully")
        void shouldUpdateBothProfileFields() {
            request = new UpdateUserProfileRequest(
                    "New Name", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            UserProfileResponse result =
                    userService.updateProfile(request);

            assertEquals("New Name", user.getFullName());
            assertEquals("new-image.png",
                    user.getProfilePictureUrl());
            assertSame(response, result);

            verify(userRepository).save(user);
            verify(userMapper).toProfileResponse(user);
        }

        // 2. Only full name updated
        @Test
        @DisplayName("Should update only full name and preserve existing profile picture URL")
        void shouldUpdateOnlyFullName() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("New Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 3. Only profile picture updated
        @Test
        @DisplayName("Should update only profile picture URL and preserve existing full name")
        void shouldUpdateOnlyProfilePictureUrl() {
            request = new UpdateUserProfileRequest(
                    "", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("new-image.png",
                    user.getProfilePictureUrl());
        }

        // 4. Both fields are empty
        @Test
        @DisplayName("Should preserve existing values when both fields are empty")
        void shouldPreserveExistingValuesWhenBothFieldsEmpty() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 5. Whitespace full name
        @Test
        @DisplayName("Should preserve existing full name when the new full name is blank")
        void shouldPreserveFullNameWhenBlank() {
            request = new UpdateUserProfileRequest(
                    "   ", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("new-image.png",
                    user.getProfilePictureUrl());
        }

        // 6. Whitespace picture URL
        @Test
        @DisplayName("Should preserve existing profile picture URL when the new URL is blank")
        void shouldPreserveProfilePictureWhenBlank() {
            request = new UpdateUserProfileRequest(
                    "New Name", "   ");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("New Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 7. Both whitespace
        @Test
        @DisplayName("Should preserve both existing fields when both contain only whitespace")
        void shouldPreserveBothFieldsWhenWhitespaceOnly() {
            request = new UpdateUserProfileRequest("   ", "   ");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 8. Spaces in name are retained
        @Test
        @DisplayName("Should update the full name while retaining leading and trailing spaces")
        void shouldUpdateFullNameWithLeadingAndTrailingSpaces() {
            request = new UpdateUserProfileRequest(
                    "  New Name  ", " ");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("  New Name  ", user.getFullName());
        }

        // 9. URL query parameters
        @Test
        @DisplayName("Should update a profile picture URL containing query parameters")
        void shouldUpdateProfilePictureWithQueryParameters() {
            String url = "https://example.com/image.png?size=200&v=1";

            request = new UpdateUserProfileRequest("", url);

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals(url, user.getProfilePictureUrl());
        }

        // 10. Special characters
        @Test
        @DisplayName("Should update a full name containing special characters")
        void shouldUpdateFullNameWithSpecialCharacters() {
            request = new UpdateUserProfileRequest(
                    "Karan @ Developer", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Karan @ Developer", user.getFullName());
        }

        // 11. Unicode
        @Test
        @DisplayName("Should update a full name containing Unicode characters")
        void shouldUpdateFullNameWithUnicodeCharacters() {
            request = new UpdateUserProfileRequest(
                    "करण बुराडकर", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("करण बुराडकर", user.getFullName());
        }

        // 12. Numbers
        @Test
        @DisplayName("Should update a full name containing numeric characters")
        void shouldUpdateFullNameWithNumbers() {
            request = new UpdateUserProfileRequest(
                    "Karan123", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Karan123", user.getFullName());
        }

        // 13. Authentication null
        @Test
        @DisplayName("Should throw UserAlreadyExistsException when authentication is null")
        void shouldThrowExceptionWhenAuthenticationIsNull() {
            SecurityContextHolder.clearContext();

            request = new UpdateUserProfileRequest(
                    "New Name", "new-image.png");

            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> userService.updateProfile(request)
            );

            verifyNoInteractions(userRepository, userMapper);
        }

        // 14. User not found
        @Test
        @DisplayName("Should throw UserNotFoundException when the authenticated user does not exist")
        void shouldThrowExceptionWhenUserNotFound() {
            request = new UpdateUserProfileRequest(
                    "New Name", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
            verifyNoInteractions(userMapper);
        }

        // 15. No save on authentication failure
        @Test
        @DisplayName("Should not save the user when authentication is null")
        void shouldNotSaveWhenAuthenticationIsNull() {
            SecurityContextHolder.clearContext();

            request = new UpdateUserProfileRequest("", "");

            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
        }

        // 16. No save on missing user
        @Test
        @DisplayName("Should not save the user when the authenticated user does not exist")
        void shouldNotSaveWhenUserNotFound() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
        }

        // 17. Correct authenticated email
        @Test
        @DisplayName("Should fetch the user using the authenticated user's email")
        void shouldUseAuthenticatedEmailForFetchingUser() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            verify(userRepository).findByEmail(email);
        }

        // 18. Null full name
        @Test
        @DisplayName("Should throw NullPointerException when the full name is null")
        void shouldThrowExceptionWhenFullNameIsNull() {
            request = new UpdateUserProfileRequest(
                    null, "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));

            assertThrows(
                    NullPointerException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
            verifyNoInteractions(userMapper);
        }

        // 19. Null picture URL
        @Test
        @DisplayName("Should throw NullPointerException when the profile picture URL is null")
        void shouldThrowExceptionWhenProfilePictureUrlIsNull() {
            request = new UpdateUserProfileRequest(
                    "New Name", null);

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));

            assertThrows(
                    NullPointerException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
            verifyNoInteractions(userMapper);
        }

        // 20. Both null
        @Test
        @DisplayName("Should throw NullPointerException when both profile fields are null")
        void shouldThrowExceptionWhenBothFieldsAreNull() {
            request = new UpdateUserProfileRequest(null, null);

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));

            assertThrows(
                    NullPointerException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
        }

        // 21. Save exactly once
        @Test
        @DisplayName("Should save the updated user exactly once")
        void shouldSaveUserExactlyOnce() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            verify(userRepository, times(1)).save(user);
        }

        // 22. Verify updated entity passed to save
        @Test
        @DisplayName("Should pass the updated user entity to the repository")
        void shouldPassUpdatedUserToRepository() {
            request = new UpdateUserProfileRequest(
                    "New Name", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            ArgumentCaptor<User> captor =
                    ArgumentCaptor.forClass(User.class);

            verify(userRepository).save(captor.capture());

            assertEquals("New Name",
                    captor.getValue().getFullName());
            assertEquals("new-image.png",
                    captor.getValue().getProfilePictureUrl());
        }

        // 23. Mapper receives saved entity
        @Test
        @DisplayName("Should pass the saved user entity to the response mapper")
        void shouldMapSavedUserToResponse() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            User savedUser = new User();
            savedUser.setEmail(email);
            savedUser.setFullName("New Name");
            savedUser.setProfilePictureUrl("old-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user))
                    .thenReturn(savedUser);
            when(userMapper.toProfileResponse(savedUser))
                    .thenReturn(response);

            userService.updateProfile(request);

            verify(userMapper).toProfileResponse(savedUser);
        }

        // 24. Return expected response
        @Test
        @DisplayName("Should return the mapped user profile response")
        void shouldReturnMappedProfileResponse() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            assertSame(response,
                    userService.updateProfile(request));
        }

        // 25. Mapper returns null
        @Test
        @DisplayName("Should return null when the response mapper returns null")
        void shouldReturnNullWhenMapperReturnsNull() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(null);

            assertNull(userService.updateProfile(request));
        }

        // 26. Save throws exception
        @Test
        @DisplayName("Should propagate the exception when the repository save operation fails")
        void shouldPropagateRepositorySaveException() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user))
                    .thenThrow(new RuntimeException("Database error"));

            assertThrows(
                    RuntimeException.class,
                    () -> userService.updateProfile(request)
            );

            verifyNoInteractions(userMapper);
        }

        // 27. Mapper throws exception
        @Test
        @DisplayName("Should propagate the exception when response mapping fails")
        void shouldPropagateMapperException() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenThrow(new RuntimeException("Mapping error"));

            assertThrows(
                    RuntimeException.class,
                    () -> userService.updateProfile(request)
            );
        }

        // 28. Different saved entity
        @Test
        @DisplayName("Should map the entity returned by the repository save operation")
        void shouldUpdateWhenRepositoryReturnsDifferentEntity() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            User savedUser = new User();
            savedUser.setEmail(email);
            savedUser.setFullName("New Name");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user))
                    .thenReturn(savedUser);
            when(userMapper.toProfileResponse(savedUser))
                    .thenReturn(response);

            UserProfileResponse result =
                    userService.updateProfile(request);

            assertSame(response, result);
            verify(userMapper).toProfileResponse(savedUser);
        }

        // 29. Fetch failure
        @Test
        @DisplayName("Should not save the user when the repository fetch operation fails")
        void shouldNotSaveWhenUserFetchFails() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenThrow(new RuntimeException("Database error"));

            assertThrows(
                    RuntimeException.class,
                    () -> userService.updateProfile(request)
            );

            verify(userRepository, never()).save(any());
        }

        // 30. Save failure means mapper not called
        @Test
        @DisplayName("Should not invoke the response mapper when saving the user fails")
        void shouldNotInvokeMapperWhenSaveFails() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user))
                    .thenThrow(new RuntimeException());

            assertThrows(
                    RuntimeException.class,
                    () -> userService.updateProfile(request)
            );

            verifyNoInteractions(userMapper);
        }

        // 31. Mapper not called on authentication failure
        @Test
        @DisplayName("Should not invoke the response mapper when authentication fails")
        void shouldNotInvokeMapperWhenAuthenticationFails() {
            SecurityContextHolder.clearContext();

            request = new UpdateUserProfileRequest("", "");

            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> userService.updateProfile(request)
            );

            verifyNoInteractions(userMapper);
        }

        // 32. Mapper not called when user missing
        @Test
        @DisplayName("Should not invoke the response mapper when the user is not found")
        void shouldNotInvokeMapperWhenUserNotFound() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> userService.updateProfile(request)
            );

            verifyNoInteractions(userMapper);
        }

        // 33. Preserve name while updating picture
        @Test
        @DisplayName("Should preserve the original full name when updating the profile picture")
        void shouldPreserveOriginalNameWhenPictureUpdated() {
            request = new UpdateUserProfileRequest(
                    "", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
        }

        // 34. Preserve picture while updating name
        @Test
        @DisplayName("Should preserve the original profile picture URL when updating the full name")
        void shouldPreserveOriginalPictureWhenNameUpdated() {
            request = new UpdateUserProfileRequest(
                    "New Name", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 35. Long name
        @Test
        @DisplayName("Should successfully update a long full name")
        void shouldUpdateWithLongFullName() {
            String longName = "A".repeat(250);

            request = new UpdateUserProfileRequest(longName, "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals(longName, user.getFullName());
        }

        // 36. Long picture URL
        @Test
        @DisplayName("Should successfully update a long profile picture URL")
        void shouldUpdateWithLongProfilePictureUrl() {
            String longUrl = "https://example.com/" + "a".repeat(500);

            request = new UpdateUserProfileRequest("", longUrl);

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals(longUrl, user.getProfilePictureUrl());
        }

        // 37. Invalid URL accepted by current implementation
        @Test
        @DisplayName("Should accept an invalid profile picture URL with the current implementation")
        void shouldAcceptInvalidUrlCurrently() {
            request = new UpdateUserProfileRequest(
                    "", "not-a-valid-url");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("not-a-valid-url",
                    user.getProfilePictureUrl());
        }

        // 38. Empty strings
        @Test
        @DisplayName("Should preserve existing profile fields when empty strings are provided")
        void shouldAcceptEmptyStringFields() {
            request = new UpdateUserProfileRequest("", "");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 39. Blank name and valid URL
        @Test
        @DisplayName("Should preserve the full name and update the profile picture URL when the full name is whitespace")
        void shouldAcceptWhitespaceFullNameAndValidUrl() {
            request = new UpdateUserProfileRequest(
                    "   ", "new-image.png");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("Old Name", user.getFullName());
            assertEquals("new-image.png",
                    user.getProfilePictureUrl());
        }

        // 40. Valid name and blank URL
        @Test
        @DisplayName("Should update the full name and preserve the profile picture URL when the URL is whitespace")
        void shouldAcceptValidFullNameAndWhitespaceUrl() {
            request = new UpdateUserProfileRequest(
                    "New Name", "   ");

            when(userRepository.findByEmail(email))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            assertEquals("New Name", user.getFullName());
            assertEquals("old-image.png",
                    user.getProfilePictureUrl());
        }

        // 41. Update authenticated user's account
        @Test
        @DisplayName("Should update the authenticated user's profile regardless of the request email")
        void shouldUpdateUsingAuthenticatedUserNotRequestEmail() {
            String authenticatedEmail = "authenticated@example.com";

            Authentication authentication = new UsernamePasswordAuthenticationToken(authenticatedEmail, "password");

            setAuthentication(authentication);

            request = new UpdateUserProfileRequest(
                    "New Name", "");

            when(userRepository.findByEmail(authenticatedEmail))
                    .thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toProfileResponse(user))
                    .thenReturn(response);

            userService.updateProfile(request);

            verify(userRepository).findByEmail(authenticatedEmail);
            assertEquals("New Name", user.getFullName());
        }
    }

}
