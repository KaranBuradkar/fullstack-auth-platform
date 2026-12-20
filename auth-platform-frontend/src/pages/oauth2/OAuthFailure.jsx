import { Link, useSearchParams } from "react-router-dom";
import { APP_ROUTES } from "../../config/AppRouteEndpoints";

const ERROR_MESSAGES = {
  oauth_failed: "Google couldn't verify your account. Please try again.",
  missing_token: "The sign-in response was incomplete. Please try again.",
};

// Backend redirects here on auth failure:
// /oauth2/failure?error=oauth_failed
export default function OAuthFailure() {
  const [searchParams] = useSearchParams();
  const error = searchParams.get("error");
  const message = ERROR_MESSAGES[error] || "Sign-in didn't go through. Please try again.";

  return (
    <div className="min-h-screen bg-ink flex items-center justify-center px-6">
      <div className="max-w-sm w-full bg-paper rounded-2xl shadow-cardHover px-8 py-10 text-center">
        <h1 className="font-display text-xl font-semibold text-ink mb-2">
          Sign-in failed
        </h1>
        <p className="text-slate-muted text-sm mb-8 leading-relaxed">{message}</p>
        <Link
          to={APP_ROUTES.AUTH.LOGIN}
          className="inline-flex items-center justify-center w-full bg-ink text-paper rounded-xl py-3 font-medium hover:bg-ink-light transition-colors"
        >
          Back to login
        </Link>
      </div>
    </div>
  );
}
