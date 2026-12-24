
import axios from "axios";

import { tokenStorage } from "../utils/storage";
import { authService } from "../services/authService";
import { authEvents } from "../utils/authEvents";
import { API_ERROR_CODE } from "../utils/ApiErrorCode";

// --------------------------------------------------
// Axios instance
// --------------------------------------------------

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_BACKEND_API_BASE_URL,
  timeout: 15000,
  headers: {
    "Content-Type": "application/json",
  },
  withCredentials: true, // Include cookies in requests
});

// --------------------------------------------------
// Shared refresh Promise
// --------------------------------------------------

// All requests receiving 401 will share this Promise.
// This prevents multiple simultaneous refresh API calls.
let refreshPromise = null;

// --------------------------------------------------
// Request interceptor
// --------------------------------------------------

axiosClient.interceptors.request.use(
  (config) => {
    const accessToken = tokenStorage.getAccessToken();

    // Always attach the latest access token from storage.
    if (accessToken) {
      config.headers = config.headers ?? {};
      config.headers.Authorization = `Bearer ${accessToken}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

// --------------------------------------------------
// Refresh token function
// --------------------------------------------------

const refreshTokens = async () => {
  // const oldRefreshToken = tokenStorage.getRefreshToken();

  // // Refresh token is required to obtain new tokens.
  // if (!oldRefreshToken) {
  //   throw new Error("Refresh token not found");
  // }

  // // Call refresh API using a separate Axios instance.
  // const response = await authService.refreshToken({
  //   refreshToken: oldRefreshToken,
  // });

  // // Extract response according to your ApiResponse structure.
  // const payload = response.data?.data ?? response.data;

  // const newAccessToken = payload?.accessToken;
  // const newRefreshToken = payload?.refreshToken;

  // // Validate refresh response.
  // if (!newAccessToken || !newRefreshToken) {
  //   throw new Error("Invalid token refresh response");
  // }

  // // Save both tokens BEFORE resolving the Promise.
  // tokenStorage.setAccessToken(newAccessToken);
  // tokenStorage.setRefreshToken(newRefreshToken);

  // // Notify React Context about updated tokens.
  // authEvents.tokensUpdated({
  //   accessToken: newAccessToken,
  //   refreshToken: newRefreshToken,
  // });

  // return newAccessToken;

  const response = await authService.refreshToken();

  const payload = response.data?.data ?? response.data;

  const newAccessToken = payload?.accessToken;

  if (!newAccessToken) {
    throw new Error("Invalid token refresh response");
  }

  tokenStorage.setAccessToken(newAccessToken);

  authEvents.tokensUpdated({
    accessToken: newAccessToken,
  });

  return newAccessToken;
};

// --------------------------------------------------
// Handle refresh failure
// --------------------------------------------------

const handleRefreshFailure = (error) => {
  const status = error.response?.status;
  const code = error.response?.data?.code;

  // Clear authentication only when refresh credentials
  // are definitely rejected or unavailable.
  if (
    !error.response ||
    status === 401 ||
    status === 403 ||
    code === API_ERROR_CODE.INVALID_REFRESH_TOKEN
  ) {
    tokenStorage.clearTokens();
    authEvents.authenticationFailed();
  }
};


/**
 * Determines whether the failed request should trigger
 * an access-token refresh.
 */
const shouldRefreshToken = (error) => {
  return (
    error.response?.status === 401 &&
    error.response?.data?.code === API_ERROR_CODE.INVALID_TOKEN &&
    error.config &&
    !error.config._retry
  );
};

/**
 * Retries the request using the latest access token.
 * Useful when another request has already refreshed the token.
 */
const retryWithLatestToken = (originalRequest) => {
  const latestAccessToken = tokenStorage.getAccessToken();

  if (!latestAccessToken) {
    return null;
  }

  const currentAuthorization =
    originalRequest.headers?.Authorization;

  const latestAuthorization = `Bearer ${latestAccessToken}`;

  // Another request has already updated the token.
  if (currentAuthorization !== latestAuthorization) {
    originalRequest.headers.Authorization = latestAuthorization;

    return axiosClient(originalRequest);
  }

  return null;
};

/**
 * Returns the existing refresh Promise or creates a new one.
 * Ensures only one refresh API request runs at a time.
 */
const getRefreshPromise = () => {
  if (!refreshPromise) {
    refreshPromise = refreshTokens()
      .catch((error) => {
        handleRefreshFailure(error);
        throw error;
      })
      .finally(() => {
        refreshPromise = null;
      });
  }

  return refreshPromise;
};

/**
 * Retries the original request using the new access token.
 */
const retryRequest = (originalRequest, accessToken) => {
  originalRequest.headers.Authorization = `Bearer ${accessToken}`;

  return axiosClient(originalRequest);
};

// --------------------------------------------------
// Response interceptor
// --------------------------------------------------

axiosClient.interceptors.response.use(
  (response) => response,

  async (error) => {
    // 1. Ignore errors that don't require token refresh.
    if (!shouldRefreshToken(error)) {
      return Promise.reject(error);
    }

    const originalRequest = error.config;

    // 2. Prevent infinite retry loops.
    originalRequest._retry = true;
    originalRequest.headers = originalRequest.headers ?? {};

    // 3. Reuse a token refreshed by another request, if available.
    const retryResponse = retryWithLatestToken(originalRequest);

    if (retryResponse) {
      return retryResponse;
    }

    try {
      // 4. Wait for the shared token refresh operation.
      const newAccessToken = await getRefreshPromise();

      // 5. Retry the original request with the new token.
      return retryRequest(originalRequest, newAccessToken);

    } catch (refreshError) {
      // 6. Propagate refresh failure to the original caller.
      return Promise.reject(refreshError);
    }
  }
);

export default axiosClient;
