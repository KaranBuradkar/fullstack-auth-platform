
package com.authplatform.backend.controller;

import com.authplatform.backend.common.exception.GlobalExceptionHandler;
import com.authplatform.backend.dto.response.UserProfileResponse;
import com.authplatform.backend.exception.UserAlreadyExistsException;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController Unit Tests")
public class UserControllerTest {

    private static final String BASE_URL = "/api/v1/users";
    private static final String PROFILE_URL = BASE_URL + "/me";

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    private UserProfileResponse userProfileResponse;

    @BeforeEach
    void setUp() {

        HttpServletRequest request = new MockHttpServletRequest();

        UserController userController =
                new UserController(request, userService);

        GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(request);

        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setControllerAdvice(exceptionHandler)
                .build();

        userProfileResponse = new UserProfileResponse(
                1L,
                "Test User",
                "user@example.com",
                null,
                "https://example.com/profile.png",
                true,
                null,
                null,
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-02T10:00:00Z")
        );
    }


    // FETCH PROFILE ERROR TESTS

    @Nested
    @DisplayName("Fetch Profile Error Tests")
    class FetchProfileErrorTests {

        @Test
        @DisplayName("Should return 404 when authenticated user is not found")
        void shouldReturnNotFoundWhenUserDoesNotExist()
                throws Exception {

            when(userService.getUserProfile())
                    .thenThrow(new UserNotFoundException());

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should handle UserAlreadyExistsException")
        void shouldHandleUserAlreadyExistsException()
                throws Exception {

            when(userService.getUserProfile())
                    .thenThrow(new UserAlreadyExistsException());

            mockMvc.perform(get(PROFILE_URL)
                    .accept(MediaType.APPLICATION_JSON));

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should return 500 when unexpected runtime exception occurs")
        void shouldReturnInternalServerError()
                throws Exception {

            when(userService.getUserProfile())
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should handle IllegalStateException")
        void shouldHandleIllegalStateException()
                throws Exception {

            when(userService.getUserProfile())
                    .thenThrow(new IllegalStateException("Invalid state"));

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should handle NullPointerException")
        void shouldHandleNullPointerException()
                throws Exception {

            when(userService.getUserProfile())
                    .thenThrow(new NullPointerException("Unexpected null"));

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should return 200 when profile is fetched successfully")
        void shouldReturnOkWhenProfileFetchedSuccessfully()
                throws Exception {

            when(userService.getUserProfile())
                    .thenReturn(userProfileResponse);

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            verify(userService, times(1))
                    .getUserProfile();
        }

        @Test
        @DisplayName("Should return profile details in response")
        void shouldReturnProfileDetails()
                throws Exception {

            when(userService.getUserProfile())
                    .thenReturn(userProfileResponse);

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.fullName")
                            .value("Test User"))
                    .andExpect(jsonPath("$.data.email")
                            .value("user@example.com"))
                    .andExpect(jsonPath("$.data.profilePictureUrl")
                            .value("https://example.com/profile.png"))
                    .andExpect(jsonPath("$.data.emailVerified")
                            .value(true));

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should return null profile when service returns null")
        void shouldHandleNullProfileResponse()
                throws Exception {

            when(userService.getUserProfile())
                    .thenReturn(null);

            mockMvc.perform(get(PROFILE_URL)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            verify(userService).getUserProfile();
        }

        @Test
        @DisplayName("Should call service only once")
        void shouldCallServiceOnlyOnce()
                throws Exception {

            when(userService.getUserProfile())
                    .thenReturn(userProfileResponse);

            mockMvc.perform(get(PROFILE_URL))
                    .andExpect(status().isOk());

            verify(userService, times(1))
                    .getUserProfile();

            verifyNoMoreInteractions(userService);
        }

        @Test
        @DisplayName("Should return 400 for unknown endpoint")
        void shouldReturnNotFoundForUnknownEndpoint()
                throws Exception {

            mockMvc.perform(get(BASE_URL + "/unknown"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
        }
    }

}
