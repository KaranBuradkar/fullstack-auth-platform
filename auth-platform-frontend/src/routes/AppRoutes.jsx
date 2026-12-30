import { Routes, Route, Navigate } from "react-router-dom";

import Login from "../pages/auth/Login";
import Register from "../pages/auth/Register";
import Dashboard from "../pages/Dashboard";
import ChangePassword from "../pages/auth/ChangePassword";
import VerifyEmail from "../pages/auth/VerifyEmail";
import ForgotPassword from "../pages/auth/ForgotPassword";
import OAuthSuccess from "../pages/oauth2/OAuthSuccess";
import OAuthFailure from "../pages/oauth2/OAuthFailure";
import UserProfile from "../pages/user/UserProfile";
import PhoneNumberAuth from "../pages/phone/PhoneNumberAuth";

import { useAuth } from "../hooks/useAuth";
import { APP_ROUTES } from "../config/AppRouteEndpoints";
import { UserProvider } from "../context/UserContext";

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to={APP_ROUTES.AUTH.LOGIN} replace />;
  }

  return children;
};

const PublicRoute = ({ children }) => {
  const { isAuthenticated } = useAuth();

  // if (isAuthenticated) {
  //   return <Navigate to={APP_ROUTES.USER.DASHBOARD} replace />;
  // }

  return children;
};

const AppRoutes = () => {
  return (
    <UserProvider>
      <Routes>
        <Route
          path={APP_ROUTES.AUTH.LOGIN}
          element={
            <PublicRoute>
              <Login />
            </PublicRoute>
          }
        />

        <Route
          path={APP_ROUTES.AUTH.REGISTER}
          element={
            <PublicRoute>
              <Register />
            </PublicRoute>
          }
        />

        <Route
          path={APP_ROUTES.OAUTH2.SUCCESS}
          element={
            <PublicRoute>
              <OAuthSuccess />
            </PublicRoute>
          }
        />

        <Route
          path={APP_ROUTES.OAUTH2.FAILURE}
          element={
            <PublicRoute>
              <OAuthFailure />
            </PublicRoute>
          }
        />

        <Route
          path={APP_ROUTES.USER.DASHBOARD}
          element={
            <ProtectedRoute>
                <Dashboard />
              </ProtectedRoute>
          }
        />

        <Route
          path={APP_ROUTES.USER.PROFILE}
          element={
            <ProtectedRoute>
              <UserProfile />
            </ProtectedRoute>
          }
        />

        <Route
          path={APP_ROUTES.AUTH.CHANGE_PASSWORD}
          element={
            <ProtectedRoute>
              <ChangePassword />
            </ProtectedRoute>
          }
        />

        <Route
          path={APP_ROUTES.AUTH.VERIFY_EMAIL}
          element={
            <ProtectedRoute>
              <VerifyEmail />
            </ProtectedRoute>
          }
        />

        <Route
          path={APP_ROUTES.AUTH.FORGOT_PASSWORD}
          element={
            <PublicRoute>
              <ForgotPassword />
            </PublicRoute>
          }
        />

        <Route
          path={APP_ROUTES.PHONE.REGISTER}
          element={
            <PublicRoute>
              <PhoneNumberAuth />
            </PublicRoute>
          }
        />

        <Route
          path="*"
          element={<Navigate to={APP_ROUTES.AUTH.LOGIN} replace />}
        />
      </Routes>
    </UserProvider>
  );
};

export default AppRoutes;