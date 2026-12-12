
import { useState } from "react";

import { userService } from "../../services/userService";
import { getApiErrorMessage } from "../../utils/apiError";

const EditUserProfile = ({ user, onCancel, onSuccess }) => {
    const [fullName, setFullName] = useState(user?.fullName || "");
    const [profilePictureUrl, setProfilePictureUrl] = useState(user?.profilePictureUrl || "");
    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);

    const validateForm = () => {
        const trimmedName = fullName.trim();
        const trimmedProfilePictureUrl = profilePictureUrl.trim();

        if (!trimmedName) {
            return "Full name is required.";
        }
        if (!trimmedProfilePictureUrl) {
            return "Profile Picture Url is required.";
        }

        if (trimmedName.length > 100) {
            return "Full name cannot exceed 100 characters.";
        }
        if (trimmedProfilePictureUrl.length > 100) {
            return "Profile Picture Url cannot exceed 100 characters.";
        }

        return "";
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        const validationError = validateForm();

        if (validationError) {
            setError(validationError);
            return;
        }

        const trimmedName = fullName.trim();
        const trimmedProfilePictureUrl = profilePictureUrl.trim();

        if (trimmedName === user?.fullName && trimmedProfilePictureUrl === user?.profilePictureUrl) {
            onCancel();
            return;
        }

        try {
            setSaving(true);
            setError("");

            const response = await userService.updateUserDetails({
                fullName: trimmedName,
                profilePictureUrl: trimmedProfilePictureUrl
            });

            if (!response.success) {
                setError(
                    response.message || "Failed to update profile."
                );
                return;
            }

            onSuccess(response.data);

        } catch (error) {
            setError(getApiErrorMessage(error));

            console.error("Update profile failed", {
                status: error?.response?.status,
                code: error?.response?.data?.code,
                requestId: error?.response?.data?.requestId,
            });
        } finally {
            setSaving(false);
        }
    };

    return (
        <form
            onSubmit={handleSubmit}
            className="space-y-5"
            noValidate
        >
            {error && (
                <div
                    role="alert"
                    className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {/* Full Name */}
            <div>
                <label
                    htmlFor="fullName"
                    className="mb-2 block text-sm font-medium text-slate-700"
                >
                    Full Name
                </label>

                <input
                    id="fullName"
                    name="fullName"
                    type="text"
                    value={fullName}
                    onChange={(event) => {
                        setFullName(event.target.value);
                        setError("");
                    }}
                    maxLength={100}
                    autoComplete="name"
                    disabled={saving}
                    required
                    placeholder="Enter your full name"
                    className="w-full rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                />

                <p className="mt-1 text-xs text-slate-400">
                    {fullName.length}/100 characters
                </p>
            </div>

            {/* Profile Url */}
            <div>
                <label
                    htmlFor="profilePictureUrl"
                    className="mb-2 block text-sm font-medium text-slate-700"
                >
                    Profile Picture URL
                </label>

                <input
                    id="profilePictureUrl"
                    name="profilePictureUrl"
                    type="text"
                    value={profilePictureUrl}
                    onChange={(event) => {
                        setProfilePictureUrl(event.target.value);
                        setError("");
                    }}
                    maxLength={100}
                    autoComplete="name"
                    disabled={saving}
                    required
                    placeholder="Enter your profile picture URL"
                    className="w-full rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                />

                <p className="mt-1 text-xs text-slate-400">
                    {profilePictureUrl.length}/100 characters
                </p>
            </div>

            {/* Email - Read Only */}
            <div>
                <label
                    htmlFor="email"
                    className="mb-2 block text-sm font-medium text-slate-700"
                >
                    Email Address
                </label>

                <input
                    id="email"
                    type="email"
                    value={user?.email || ""}
                    disabled
                    className="w-full cursor-not-allowed rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-500"
                />

                <p className="mt-1 text-xs text-slate-400">
                    Email cannot be changed from this form.
                </p>
            </div>

            {/* Actions */}
            <div className="flex flex-col-reverse gap-3 pt-2 sm:flex-row sm:justify-end">
                <button
                    type="button"
                    onClick={onCancel}
                    disabled={saving}
                    className="rounded-lg border border-slate-300 px-5 py-2.5 text-sm font-semibold text-slate-600 transition hover:bg-slate-50 disabled:opacity-50"
                >
                    Cancel
                </button>

                <button
                    type="submit"
                    disabled={saving || !profilePictureUrl.trim()}
                    className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                >
                    {saving ? (
                        <>
                            <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
                            Saving...
                        </>
                    ) : (
                        "Save Changes"
                    )}
                </button>
            </div>
        </form>
    );
};

export default EditUserProfile;
