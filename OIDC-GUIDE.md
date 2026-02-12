# OIDC (OpenID Connect) Implementation Guide

## What is OIDC?

OpenID Connect (OIDC) is an identity layer built on top of OAuth 2.0. It allows clients to verify the identity of users and obtain basic profile information.

### Key OIDC Components in This Application:

1. **ID Token** - A JWT token containing user identity information
2. **Access Token** - Used to access protected resources
3. **UserInfo Endpoint** - Provides additional user profile information
4. **Authorization Code Flow** - Secure flow for web applications

## OIDC Flow in This Application

```
1. User clicks login → Redirected to Okta (Authorization Server)
2. User authenticates with Okta
3. Okta redirects back with authorization code
4. Application exchanges code for tokens:
   - ID Token (identity information)
   - Access Token (API access)
   - Refresh Token (optional)
5. Application validates ID Token
6. User is authenticated and can access protected resources
```

## OIDC Endpoints in This Application

### Browser-Based OIDC Endpoints (requires login)

| Endpoint | Description |
|----------|-------------|
| `/home` | Home page after OIDC login |
| `/userinfo` | User information from OIDC UserInfo endpoint |
| `/idtoken` | **ID Token claims** (core OIDC feature) |
| `/accesstoken` | Access token information |

### API Endpoints (requires JWT Bearer token)

| Endpoint | Description |
|----------|-------------|
| `/api/protected` | Protected API endpoint with JWT validation |

### Public Endpoints

| Endpoint | Description |
|----------|-------------|
| `/` | Landing page |
| `/oauth2/authorization/okta` | Initiates OIDC flow |
| `/logout` | OIDC logout (signs out from both app and Okta) |

## OIDC Configuration Explained

### In `application.properties`:

```properties
# OIDC requires the 'openid' scope
spring.security.oauth2.client.registration.okta.scope=openid,profile,email

# OIDC uses authorization_code grant type
spring.security.oauth2.client.registration.okta.authorization-grant-type=authorization_code

# OIDC Provider issuer URI (for discovery)
spring.security.oauth2.client.provider.okta.issuer-uri=https://your-domain.okta.com/oauth2/default
```

### Key Scopes:

- **openid** (Required) - Identifies this as an OIDC request, returns ID Token
- **profile** - Access to profile claims (name, family_name, given_name, etc.)
- **email** - Access to email and email_verified claims

## OIDC Tokens

### 1. ID Token (JWT)

The ID Token is a JSON Web Token (JWT) that contains claims about the authentication event and user.

**Standard Claims:**
- `iss` - Issuer (Okta domain)
- `sub` - Subject (unique user identifier)
- `aud` - Audience (your client ID)
- `exp` - Expiration time
- `iat` - Issued at time
- `auth_time` - Time of authentication
- `nonce` - Value to prevent replay attacks

**Profile Claims (with 'profile' scope):**
- `name` - Full name
- `given_name` - First name
- `family_name` - Last name
- `preferred_username` - Username

**Email Claims (with 'email' scope):**
- `email` - Email address
- `email_verified` - Email verification status

**Example:**
```bash
curl http://localhost:8080/idtoken
```

### 2. Access Token

Used to access protected resources (APIs). Can be a JWT or opaque token.

**Example:**
```bash
curl http://localhost:8080/accesstoken
```

## Testing OIDC Flow

### 1. Browser-Based OIDC Login

```bash
# Start the application
mvn spring-boot:run

# Open browser
http://localhost:8080

# Click "login with OIDC"
# You'll be redirected to Okta
# After login, you'll be back at /home with OIDC session
```

### 2. Access OIDC UserInfo

Once logged in via browser:

```bash
# Get user information
curl http://localhost:8080/userinfo --cookie "JSESSIONID=your-session-id"

# Get ID Token details
curl http://localhost:8080/idtoken --cookie "JSESSIONID=your-session-id"

# Get Access Token details
curl http://localhost:8080/accesstoken --cookie "JSESSIONID=your-session-id"
```

### 3. API Access with JWT Token

For API access without browser session:

```bash
# Get access token from Okta
curl -X POST "https://your-domain.okta.com/oauth2/default/v1/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials" \
  -d "scope=openid profile email" \
  -u "CLIENT_ID:CLIENT_SECRET"

# Use the access token
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/api/protected
```

## OIDC Logout

This application implements **OIDC Single Logout**:

```java
// Configured in SecurityConfig.java
OidcClientInitiatedLogoutSuccessHandler
```

When you access `/logout`:
1. Local session is invalidated
2. User is redirected to Okta's logout endpoint
3. Okta signs user out from all applications
4. User is redirected back to your application

```bash
# Logout
http://localhost:8080/logout
```

## OIDC vs OAuth 2.0

| Feature | OAuth 2.0 | OIDC |
|---------|-----------|------|
| Purpose | Authorization | Authentication + Authorization |
| Returns | Access Token | ID Token + Access Token |
| User Identity | No standard way | ID Token with claims |
| UserInfo Endpoint | No | Yes |
| Scope | Custom scopes | Requires 'openid' scope |

## OIDC Discovery

OIDC supports automatic configuration discovery. Okta provides a discovery document at:

```
https://your-domain.okta.com/oauth2/default/.well-known/openid-configuration
```

This document contains:
- Authorization endpoint
- Token endpoint
- UserInfo endpoint
- JWKS (JSON Web Key Set) URI
- Supported scopes
- Supported response types

Spring Security automatically uses this for configuration when you provide the `issuer-uri`.

## Security Features

### ID Token Validation

The application automatically validates:
- ✅ Signature (using Okta's public keys from JWKS endpoint)
- ✅ Issuer (`iss` claim matches your Okta domain)
- ✅ Audience (`aud` claim matches your client ID)
- ✅ Expiration (`exp` claim is in the future)
- ✅ Issued At (`iat` claim is not in the future)

### Access Token Validation

For API endpoints:
- ✅ JWT signature validation
- ✅ Issuer validation
- ✅ Expiration validation

## Okta OIDC Setup

### Application Settings in Okta:

1. **Application Type**: Web Application
2. **Grant Types**: 
   - ✅ Authorization Code
   - ✅ Refresh Token (optional)
3. **Sign-in redirect URIs**: 
   - `http://localhost:8080/login/oauth2/code/okta`
4. **Sign-out redirect URIs**: 
   - `http://localhost:8080`
5. **Trusted Origins** (for CORS):
   - Origin: `http://localhost:8080`
   - Type: CORS and Redirect

## Advanced OIDC Features

### Custom Claims

You can add custom claims to the ID Token in Okta:

1. Go to **Security** → **API** → **Authorization Servers**
2. Edit your authorization server
3. Go to **Claims** tab
4. Add custom claims (e.g., department, role, etc.)

These will appear in the ID Token and can be accessed via:

```java
@GetMapping("/custom-claims")
public Map<String, Object> customClaims(@AuthenticationPrincipal OidcUser user) {
    return user.getClaims(); // Includes custom claims
}
```

### Refresh Tokens

To enable refresh tokens, update Okta application settings:
1. Enable "Refresh Token" grant type
2. Spring Security will automatically handle token refresh

### PKCE (Proof Key for Code Exchange)

Spring Security automatically uses PKCE for enhanced security in the authorization code flow.

## Troubleshooting

### Common Issues:

1. **"invalid_client" error**
   - Check client ID and secret are correct
   - Verify credentials are for the correct Okta environment

2. **Redirect URI mismatch**
   - Ensure redirect URI in Okta exactly matches: `http://localhost:8080/login/oauth2/code/okta`

3. **Token validation fails**
   - Verify `issuer-uri` matches your Okta domain
   - Check that token hasn't expired
   - Ensure clock is synchronized

4. **Missing user information**
   - Add required scopes: `openid,profile,email`
   - Check scope configuration in Okta application

## Resources

- [OpenID Connect Specification](https://openid.net/connect/)
- [Okta OIDC Documentation](https://developer.okta.com/docs/concepts/oauth-openid/)
- [Spring Security OIDC](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html)
