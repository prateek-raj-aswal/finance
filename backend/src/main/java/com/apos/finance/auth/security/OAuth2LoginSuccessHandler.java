package com.apos.finance.auth.security;

import com.apos.finance.auth.entity.User;
import com.apos.finance.auth.service.AuditLogService;
import com.apos.finance.auth.service.JwtTokenService;
import com.apos.finance.auth.service.UserProvisioningService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserProvisioningService userProvisioningService;
    private final JwtTokenService jwtTokenService;
    private final AuditLogService auditLogService;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                         HttpServletResponse response,
                                         Authentication authentication) throws IOException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();

        String provider = oauthToken.getAuthorizedClientRegistrationId().toUpperCase();
        String providerId = oauthUser.getName();
        String email = oauthUser.getAttribute("email");
        String displayName = oauthUser.getAttribute("name");
        String avatarUrl = oauthUser.getAttribute("picture");

        User user = userProvisioningService.findOrCreateUser(provider, providerId, email, displayName, avatarUrl);

        String accessToken = jwtTokenService.issueAccessToken(user);
        String refreshToken = jwtTokenService.issueRefreshToken(user);

        String ipAddress = extractClientIp(request);
        auditLogService.recordLogin(user.getId(), user.getWorkspaceId(), ipAddress);

        String redirectUrl = frontendBaseUrl + "/auth/callback?accessToken=" + accessToken
                + "&refreshToken=" + refreshToken;
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
