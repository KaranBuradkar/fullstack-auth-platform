import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../../config/AppRouteEndpoints";
import { authService } from "../../services/authService";
import { useAuth } from "../../hooks/useAuth";
import { useUser } from "../../hooks/useUser";
import { getApiErrorMessage } from "../../utils/apiError";

export default function PhoneNumberAuth() {
  const [accountName, setAccountName] = useState("");
  const [phoneNumber, setPhoneNumber] = useState("");
  const [otp, setOtp] = useState("");
  const [otpStep, setOtpStep] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const navigate = useNavigate();
  const { setAuthTokens } = useAuth();
  const { setUser } = useUser();

  const maskedPhoneNumber = phoneNumber.length === 10
     ? `${phoneNumber.slice(0, 2)}******${phoneNumber.slice(-2)}`
     : phoneNumber;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    setLoading(true);

    try {
      const userData = {
        fullName: accountName,
        phoneNumber: phoneNumber,
      };
      const response = await authService.registerWithPhoneNumber(userData);

      if (!response?.success) {
        setError(
          typeof response?.message === "string" &&
          response.message.trim()
            ? response.message
            : "Could not send an OTP. Please try again."
        );
        return;
      }
      setOtp("");
      setOtpStep(true);
      setMessage(response.message || "OTP sent to your phone number.");
    } catch (error) {
      setError(getApiErrorMessage(error));
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");

    if (!/^\d{6}$/.test(otp)) {
      setError("Please enter the 6-digit OTP.");
      return;
    }

    setLoading(true);
    try {
      const response = await authService.verifyPhoneNumberOTP({
        phoneNumber,
        otp,
      });

      console.log("Response: ", response.success, response);

      if (!response?.success || !response?.data) {
        setError(response?.message || "OTP verification failed.");
        return;
      }

      const data = response.data;
      if (typeof data.accessToken !== "string" || !data.accessToken) {
        setError(
          "OTP was accepted, but the server did not return an access token."
        );
        return;
      }

      console.log("Response: ", response.success, data);

      setAuthTokens(data.accessToken);
      setUser({
        id: data.id,
        fullName: data.fullName || accountName,
        email: data.email,
        phoneNumber: data.phoneNumber || phoneNumber,
        emailVerified: data.emailVerified,
        role: data.role,
      });
      navigate(APP_ROUTES.USER.DASHBOARD, { replace: true });
    } catch (error) {
      setError(getApiErrorMessage(error));
    } finally {
      setLoading(false);
    }
  };

  const handleResendOtp = async () => {
    setError("");
    setMessage("");
    setLoading(true);

    try {
      const response = await authService.resendPhoneNumberOTP({ phoneNumber });
      if (!response?.success) {
        setError(
          response?.message || "Could not resend the OTP. Please try again."
        );
        return;
      }

      setOtp("");
      setMessage(response.message || "A new OTP has been sent.");
    } catch (error) {
      setError(getApiErrorMessage(error));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4">
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-lg">

        {/* Header */}
        <div className="mb-8 text-center">
          <h1 className="text-2xl font-bold text-gray-900">
            {otpStep ? "Verify your phone number" : "Phone Number Authentication"}
          </h1>

          <p className="mt-2 text-sm text-gray-500">
            {otpStep
              ? "Enter the 6-digit code sent to your phone."
              : "Enter your account details to continue."}
          </p>
        </div>

        {message && (
          <p
            role="status"
            className="mb-4 rounded-lg bg-green-50 p-3 text-sm text-green-700"
          >
            {message}
          </p>
        )}

        {error && (
          <p
            role="alert"
            className="mb-4 rounded-lg bg-red-50 p-3 text-sm text-red-700"
          >
            {error}
          </p>
        )}

        {!otpStep ? (
          <form onSubmit={handleSubmit} className="space-y-5">
            {/* Account Name */}
            <div>
              <label
                htmlFor="account-name"
                className="mb-2 block text-sm font-medium text-gray-700"
              >
                Account Name
              </label>
              <input
                id="account-name"
                type="text"
                value={accountName}
                onChange={(e) => setAccountName(e.target.value)}
                placeholder="Enter your account name"
                required
                className="w-full rounded-lg border border-gray-300 px-4 py-3 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
              />
            </div>

            {/* Phone Number */}
            <div>
              <label
                htmlFor="phone-number"
                className="mb-2 block text-sm font-medium text-gray-700"
              >
                Phone Number
              </label>
              <div className="flex gap-2">
                <span className="flex items-center rounded-lg border border-gray-300 bg-gray-50 px-3 text-gray-700">
                  +91
                </span>
                <input
                  id="phone-number"
                  type="tel"
                  value={phoneNumber}
                  onChange={(e) =>
                    setPhoneNumber(e.target.value.replace(/\D/g, "").slice(0, 10))
                  }
                  placeholder="Enter 10-digit number"
                  required
                  maxLength={10}
                  pattern="[6-9][0-9]{9}"
                  className="w-full rounded-lg border border-gray-300 px-4 py-3 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                />
              </div>
            </div>

            {/* Submit */}
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-lg bg-blue-600 py-3 font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {loading ? "Sending OTP..." : "Continue"}
            </button>
          </form>
        ) : (
          <>
            <div className="mb-5 rounded-lg bg-gray-50 p-4">
              <p className="text-sm text-gray-500">Account name</p>
              <p className="mt-1 font-medium text-gray-900">{accountName}</p>
              <p className="mt-3 text-sm text-gray-500">Phone number</p>
              <p className="mt-1 font-medium text-gray-900">
                +91 {maskedPhoneNumber}
              </p>
            </div>

            <form onSubmit={handleVerifyOtp} className="space-y-4">
              <label
                htmlFor="phone-otp"
                className="block text-sm font-medium text-gray-700"
              >
                Enter OTP
              </label>
              <input
                id="phone-otp"
                type="text"
                inputMode="numeric"
                autoComplete="one-time-code"
                maxLength={6}
                value={otp}
                onChange={(e) =>
                  setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))
                }
                placeholder="Enter 6-digit OTP"
                required
                className="w-full rounded-lg border border-gray-300 px-4 py-3 text-center text-xl tracking-[0.5em] outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
              />
              <button
                type="submit"
                disabled={loading || otp.length !== 6}
                className="w-full rounded-lg bg-blue-600 py-3 font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60"
              >
                {loading ? "Verifying..." : "Verify and Continue"}
              </button>
              <button
                type="button"
                onClick={handleResendOtp}
                disabled={loading}
                className="w-full py-2 text-sm font-medium text-blue-600 hover:text-blue-700 disabled:opacity-60"
              >
                {loading ? "Please wait..." : "Resend OTP"}
              </button>
            </form>
          </>
        )}

        {/* Login Link */}
        {!otpStep && (
          <div className="mt-2 flex justify-end">
            <Link
              to={APP_ROUTES.AUTH.LOGIN}
              className="text-sm font-medium text-blue-600
            hover:text-blue-700 hover:underline"
            >
              Return to Login?
            </Link>
          </div>
        )}

        <p className="mt-6 text-center text-xs text-gray-500">
          By continuing, you agree to our Terms & Privacy Policy.
        </p>
      </div>
    </div>
  );
}
