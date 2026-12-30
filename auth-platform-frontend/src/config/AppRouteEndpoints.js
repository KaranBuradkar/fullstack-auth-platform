// Centralize endpoints of frontend app routes
export const APP_ROUTES = {

    // Authentication and Authorization
    AUTH: {
        LOGIN: "/login",
        REGISTER: "/register",
        CHANGE_PASSWORD: "/change-password",
        VERIFY_EMAIL: "/verify-email",
        FORGOT_PASSWORD: "/forgot-password"
    },

    // OAuth2 related routes
    OAUTH2: {
        SUCCESS: "/oauth2/success",
        FAILURE: "/oauth2/failure"
    },

    // Phone related routes
    PHONE: {
        REGISTER: "/phone/register",
        VERIFICATION: "/phone/verify"
    },

    // User details and personalizations
    USER: {
        PROFILE: "/profile",
        DASHBOARD: "/dashboard",
    }
}