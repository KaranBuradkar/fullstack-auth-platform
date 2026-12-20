import axiosClient from "../api/axiosClient";
import { API_ENDPOINTS } from '../api/endpoints'

// Handles API requests related to user operations
export const userService = {
    
    // Get user details
    async userDetails() {
        const response = await axiosClient.get(API_ENDPOINTS.USER.PROFILE);
        return response.data;
    },

    // Update user details
    async updateUserDetails(payload) {
        const response = await axiosClient.patch(API_ENDPOINTS.USER.PROFILE, payload);
        return response.data;
    }
}