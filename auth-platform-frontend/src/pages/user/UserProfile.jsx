
import { useEffect, useState } from "react";

import { userService } from "../../services/userService";
import { getApiErrorMessage } from "../../utils/apiError";

import EditUserProfile from "./EditUserProfile";
import ProfileField from "./ProfileField";

const UserProfile = () => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [editing, setEditing] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    useEffect(() => {
        let ignore = false;

        const loadProfile = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await userService.userDetails();

                if (ignore) return;

                if (response.success) {
                    setUser(response.data);
                } else {
                    setError(
                        response.message || "Failed to fetch user profile"
                    );
                }
            } catch (error) {
                if (ignore) return;

                setError(getApiErrorMessage(error));

                console.error("Load profile failed", {
                    status: error?.response?.status,
                    code: error?.response?.data?.code,
                    requestId: error?.response?.data?.requestId,
                });
            } finally {
                if (!ignore) {
                    setLoading(false);
                }
            }
        };

        loadProfile();

        return () => {
            ignore = true;
        };
    }, []);

    const handleUpdateSuccess = (updatedUser) => {
        setUser(updatedUser);
        setEditing(false);
        setSuccess("Profile updated successfully.");
        setError("");
    };

    const handleCancel = () => {
        setEditing(false);
        setError("");
    };

    if (loading) {
        return (
            <div className="px-6 py-8 text-sm text-slate-500">
                Loading profile...
            </div>
        );
    }

    if (!user) {
        return (
            <div className="rounded-xl border border-amber-200 bg-amber-50 p-4">
                <p className="font-semibold text-amber-800">
                    Profile unavailable
                </p>

                <p className="mt-1 text-sm text-amber-700">
                    {error || "Unable to load your profile."}
                </p>
            </div>
        );
    }

    return (
        <div className="border-t border-slate-100 px-6 py-7 sm:px-8">

            {/* Header */}
            <div className="mb-6 flex items-center justify-between gap-3">
                <h2 className="text-sm font-semibold uppercase tracking-wider text-slate-400">
                    User Profile
                </h2>

                {!editing && (
                    <button
                        type="button"
                        onClick={() => {
                            setEditing(true);
                            setSuccess("");
                        }}
                        className="rounded-lg bg-blue-50 px-4 py-2 text-sm font-semibold text-blue-600 transition hover:bg-blue-100"
                    >
                        Edit Profile
                    </button>
                )}
            </div>

            {/* Success Message */}
            {success && (
                <div
                    role="status"
                    className="mb-5 rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700"
                >
                    {success}
                </div>
            )}

            {/* Profile Header */}
            <div className="mb-6 flex items-center gap-4">
                {user.profilePictureUrl ? (
                    <img
                        src={user.profilePictureUrl}
                        alt={user.fullName || "Profile"}
                        className="h-16 w-16 rounded-full object-cover ring-4 ring-blue-50"
                    />
                ) : (
                    <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-full bg-blue-100 text-2xl font-bold text-blue-600 ring-4 ring-blue-50">
                        {user.fullName?.charAt(0)?.toUpperCase() || "U"}
                    </div>
                )}

                <div className="min-w-0">
                    <h3 className="break-words text-lg font-bold text-slate-900">
                        {user.fullName || "Name not available"}
                    </h3>

                    <p className="break-all text-sm text-slate-500">
                        {user.email || "Email not available"}
                    </p>

                    <span
                        className={`mt-2 inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ${
                            user.status === "ACTIVE"
                                ? "bg-emerald-100 text-emerald-700"
                                : "bg-red-100 text-red-700"
                        }`}
                    >
                        {user.status || "UNKNOWN"}
                    </span>
                </div>
            </div>

            {/* Edit / View */}
            {editing ? (
                <EditUserProfile
                    user={user}
                    onCancel={handleCancel}
                    onSuccess={handleUpdateSuccess}
                />
            ) : (
                <div className="overflow-hidden rounded-xl border border-slate-200 divide-y divide-slate-100">

                    <ProfileField label="User ID" value={user.id} />

                    <ProfileField label="Full Name" value={user.fullName} />

                    <ProfileField label="Email" value={user.email} />

                    <ProfileField label="Role" value={user.role} />

                    <ProfileField
                        label="Authentication Provider"
                        value={user.provider}
                    />

                    <ProfileField
                        label="Email Verified"
                        value={user.emailVerified ? "Verified" : "Not Verified"}
                        badge={user.emailVerified}
                    />

                    <ProfileField
                        label="Account Status"
                        value={user.status}
                        badge={user.status === "ACTIVE"}
                    />

                    <ProfileField
                        label="Created At"
                        value={
                            user.createdAt
                                ? new Date(user.createdAt).toLocaleString()
                                : null
                        }
                    />

                    <ProfileField
                        label="Last Updated"
                        value={
                            user.updatedAt
                                ? new Date(user.updatedAt).toLocaleString()
                                : null
                        }
                    />

                </div>
            )}
        </div>
    );
};

export default UserProfile;
