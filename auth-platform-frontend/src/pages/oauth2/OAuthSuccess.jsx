import { useEffect, useRef } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";
import { authService } from "../../services/authService";
import { APP_ROUTES } from '../../config/AppRouteEndpoints';

// Backend redirects here after a successful Google login:
// /oauth2/success?code=...
export default function OAuthSuccess() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { setAuthTokens } = useAuth();
  const handled = useRef(false);

  useEffect(() => {
    if (handled.current) return;
    handled.current = true;

    const handleOAuthSuccess = async () => {
      try {
        const authCode = searchParams.get("code");

        if (!authCode || authCode.trim() === "" || authCode === "undefined" || authCode === "null") {
          navigate("/oauth2/failure?error=missing_token", { replace: true });
          return;
        }        

        const response = await authService.exchangeAuthCodeForTokens({authCode: authCode});        
      
        const data = response.data;

        const accessToken = data.accessToken;
        const refreshToken = data.refreshToken;
        
        if (!accessToken || !refreshToken) {
          navigate(`${APP_ROUTES.OAUTH2.FAILURE}?error=invalid_token`, { replace: true });
          return;
        }

        setAuthTokens(accessToken, refreshToken);
        navigate("/dashboard", { replace: true });
      } catch (error) {
        console.error("Error during OAuth2 token exchange:", error);
        navigate(`${APP_ROUTES.OAUTH2.FAILURE}?error=token_exchange_failed`, { replace: true });
      }
    }

    handleOAuthSuccess();

  }, [searchParams, navigate]);

  return (
    <div className="min-h-screen bg-ink flex items-center justify-center">
      <div className="flex flex-col items-center gap-4">
        <div className="w-8 h-8 border-2 border-teal border-t-transparent rounded-full animate-spin" />
        <p className="text-paper/70 text-sm font-body">Signing you in…</p>
      </div>
    </div>
  );
}
