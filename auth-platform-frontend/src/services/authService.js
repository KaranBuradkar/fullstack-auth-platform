import axiosClient from "../api/axiosClient";
import { API_ENDPOINTS } from '../api/endpoints'

// Handles API requests related to authentication operations
export const authService = {

    // Create new user account
    async register(userData) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.REGISTER, userData);
        return response.data;
    },

    // Login user account
    async login(credentials) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.LOGIN, credentials);
        return response.data;
    },

    // Update user refresh token
    async refreshToken() {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.REFRESH_TOKEN);
        return response.data;
    },

    // Logout user account from browser and 
    // set invalid current refresh token
    async logout() {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.LOGOUT);
        return response.data;
    },

    // Change user password using current password
    async changePassword(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.CHANGE_PASSWORD, payload);
        return response.data;
    },

    // Send OTP on email address
    async sendEmailOTP(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.SEND_EMAIL_OTP, payload);
        return response.data;
    },

    // Send OTP on email address
    async verifyEmailOTP(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.VERIFY_EMAIL_OTP, payload);
        return response.data;
    },

    // Send OTP on email address
    async sendForgotPasswordOTP(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.FORGOT_PASSWORD, payload);
        return response.data;
    },

    // Reset password with OTP
    async resetPassword(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.AUTH.RESET_PASSWORD, payload);
        return response.data;
    },

    // Exchange oauth2 code with access and refresh tokens
    async exchangeAuthCodeForTokens(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.OAUTH2.AUTH_CODE_EXCHANGE, payload);
        return response.data;
    },

    // Register with phone number
    async registerWithPhoneNumber(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.PHONE.REGISTER, payload);
        return response.data;
    },

    // Verify a phone number OTP and receive the authenticated user session
    async verifyPhoneNumberOTP(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.PHONE.VERIFY_OTP, payload);
        return response.data;
    },

    // Resend an OTP to a phone number
    async resendPhoneNumberOTP(payload) {
        const response = await axiosClient.post(API_ENDPOINTS.PHONE.RESEND_OTP, payload);
        return response.data;
    },
}