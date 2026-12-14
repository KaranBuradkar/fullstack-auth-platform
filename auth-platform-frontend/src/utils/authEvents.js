
let onAccessTokenUpdated = null;
let onAuthenticationFailed = null;

export const authEvents = {
  register({ onTokenUpdated, onAuthFailed }) {
    onAccessTokenUpdated = onTokenUpdated;
    onAuthenticationFailed = onAuthFailed;

    return () => {
      onAccessTokenUpdated = null;
      onAuthenticationFailed = null;
    };
  },

  tokenUpdated(token) {
    onAccessTokenUpdated?.(token);
  },

  authenticationFailed() {
    onAuthenticationFailed?.();
  },
};
