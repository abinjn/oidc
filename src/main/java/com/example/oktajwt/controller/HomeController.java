package com.example.oktajwt.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "Welcome! Please <a href='/oauth2/authorization/okta'>login with OIDC</a> | <a href='/logout'>Logout</a>";
    }

    @GetMapping("/home")
    public Map<String, Object> home(@AuthenticationPrincipal OidcUser user) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to the OIDC protected area!");
        response.put("username", user.getEmail());
        response.put("fullName", user.getFullName());
        response.put("subject", user.getSubject());
        return response;
    }

    /**
     * OIDC UserInfo endpoint - returns information from UserInfo endpoint
     */
    @GetMapping("/userinfo")
    public Map<String, Object> userInfo(@AuthenticationPrincipal OidcUser user) {
        Map<String, Object> response = new HashMap<>();
        response.put("email", user.getEmail());
        response.put("name", user.getFullName());
        response.put("givenName", user.getGivenName());
        response.put("familyName", user.getFamilyName());
        response.put("subject", user.getSubject());
        response.put("claims", user.getClaims());
        response.put("authorities", user.getAuthorities());
        return response;
    }

    /**
     * OIDC ID Token - returns ID Token claims
     */
    @GetMapping("/idtoken")
    public Map<String, Object> idToken(@AuthenticationPrincipal OidcUser user) {
        OidcIdToken idToken = user.getIdToken();
        
        Map<String, Object> response = new HashMap<>();
        response.put("tokenValue", idToken.getTokenValue());
        response.put("issuedAt", idToken.getIssuedAt());
        response.put("expiresAt", idToken.getExpiresAt());
        response.put("claims", idToken.getClaims());
        response.put("issuer", idToken.getIssuer());
        response.put("subject", idToken.getSubject());
        response.put("audience", idToken.getAudience());
        
        return response;
    }

    /**
     * OIDC Access Token - returns access token information
     */
    @GetMapping("/accesstoken")
    public Map<String, Object> accessToken(@AuthenticationPrincipal OidcUser user) {
        Map<String, Object> response = new HashMap<>();
        response.put("tokenValue", user.getAccessToken().getTokenValue());
        response.put("tokenType", user.getAccessToken().getTokenType().getValue());
        response.put("scopes", user.getAccessToken().getScopes());
        response.put("issuedAt", user.getAccessToken().getIssuedAt());
        response.put("expiresAt", user.getAccessToken().getExpiresAt());
        
        return response;
    }

    /**
     * API endpoint protected with JWT validation
     */
    @GetMapping("/api/protected")
    public Map<String, Object> protectedApi(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "This is a protected API endpoint using JWT");
        response.put("subject", jwt.getSubject());
        response.put("issuer", jwt.getIssuer());
        response.put("issuedAt", jwt.getIssuedAt());
        response.put("expiresAt", jwt.getExpiresAt());
        response.put("claims", jwt.getClaims());
        return response;
    }
}
