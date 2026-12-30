// Backend base url
const BACKEND_BASE_URL = import.meta.env.VITE_BACKEND_API_BASE_URL;

// Centralize endpoints of backend api calling
// https://authplatform.com/api/v1/ + API_ENDPOINTS
export const API_ENDPOINTS = {

    // Authentication backend api endpoints
    AUTH: {
        LOGIN: "/api/v1/auth/login",
        REGISTER: "/api/v1/auth/register",
        REFRESH_TOKEN: "/api/v1/auth/refresh",
        LOGOUT: "/api/v1/auth/logout",
        SEND_EMAIL_OTP: "/api/v1/auth/otp/email/send",
        VERIFY_EMAIL_OTP: "/api/v1/auth/otp/email/verify",
        CHANGE_PASSWORD: "/api/v1/auth/password/change",
        FORGOT_PASSWORD: "/api/v1/auth/password/forgot",
        RESET_PASSWORD: "/api/v1/auth/password/reset",
    },

    // Phone number registration and OTP authentication
    PHONE: {
        REGISTER: "/api/v1/auth/phone/register/request-otp",
        VERIFY_OTP: "/api/v1/auth/otp/phone/verify",
        RESEND_OTP: "/api/v1/auth/otp/phone/send",
    },

    // OAuth2 related api endpoints
    OAUTH2: {
        GOOGLE_LOGIN_URL: `${BACKEND_BASE_URL}/oauth2/authorization/google`,
        AUTH_CODE_EXCHANGE: `/api/v1/oauth2/exchange`
    },

    // User profile related backend api endpoints
    USER: {
        PROFILE: "/api/v1/users/me"
    }
};