# Spring Boot Okta OIDC Application

A Spring Boot application that implements **OpenID Connect (OIDC)** authentication with Okta, handles OAuth2 login redirects, and validates JWT tokens.

## Features

- ✅ **OIDC Authentication** with Okta redirect
- ✅ **ID Token** validation and claims extraction
- ✅ **Access Token** management
- ✅ **UserInfo Endpoint** integration
- ✅ **OIDC Logout** (single sign-out)
- ✅ **JWT token validation** for API endpoints
- ✅ Both browser-based OIDC login and API token authentication

## What is OIDC?

OpenID Connect (OIDC) is an identity layer on top of OAuth 2.0. Unlike plain OAuth 2.0 (which is for authorization), OIDC provides:
- **Authentication** - Verifies who the user is
- **ID Token** - A JWT containing user identity claims
- **UserInfo Endpoint** - Standardized way to get user profile data
- **Standardized Claims** - email, name, profile, etc.

This application uses OIDC for secure user authentication and returns ID tokens with user claims.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- An Okta developer account

## Okta Setup

### 1. Create an Okta Account
1. Go to https://developer.okta.com/signup/
2. Sign up for a free developer account

### 2. Create an OIDC Application in Okta
1. Log in to your Okta dashboard
2. Navigate to **Applications** → **Applications**
3. Click **Create App Integration**
4. Select **OIDC - OpenID Connect** (Important for OIDC!)
5. Select **Web Application**
6. Configure:
   - **App integration name**: Spring Boot OIDC App
   - **Grant type**: 
     - ✅ Authorization Code (required for OIDC)
     - ✅ Refresh Token (optional)
   - **Sign-in redirect URIs**: `http://localhost:8080/login/oauth2/code/okta`
   - **Sign-out redirect URIs**: `http://localhost:8080`
   - **Controlled access**: Choose based on your needs
7. Click **Save**
8. Note down the **Client ID** and **Client Secret**
9. Under the **General** tab, verify scopes include: `openid`, `profile`, `email`

### 3. Get Your Okta Domain
1. In your Okta dashboard, look at the URL
2. Your domain will be something like: `dev-12345.okta.com`
3. Your issuer URL will be: `https://dev-12345.okta.com/oauth2/default`

## Configuration

Update `src/main/resources/application.properties` with your Okta credentials:

```properties
okta.oauth2.issuer=https://YOUR_DOMAIN.okta.com/oauth2/default
okta.oauth2.client-id=YOUR_CLIENT_ID
okta.oauth2.client-secret=YOUR_CLIENT_SECRET

spring.security.oauth2.resourceserver.jwt.issuer-uri=https://YOUR_DOMAIN.okta.com/oauth2/default
```

Replace:
- `YOUR_DOMAIN` with your Okta domain (e.g., dev-12345.okta.com)
- `YOUR_CLIENT_ID` with your application's client ID
- `YOUR_CLIENT_SECRET` with your application's client secret

## Build and Run

### Using Maven

```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

### Using Java

```bash
# Build
mvn clean package

# Run
java -jar target/okta-jwt-app-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Testing the Application

### 1. Browser-Based Login (OAuth2 Flow)

1. Open your browser and go to: `http://localhost:8080`
2. Click the "login" link
3. You'll be redirected to Okta's login page
4. Enter your Okta credentials
5. After successful authentication, you'll be redirected back to `/home`

### 2. Protected Endpoints

Once logged in via browser:
- `GET /home` - Returns welcome message with user info
- `GET /userinfo` - Returns detailed user information

### 3. API Endpoints with JWT Token

For API access, you need to get a JWT token first.

#### Get a JWT Token

You can get a token using the OAuth2 password grant (if enabled) or by using Okta's API:

```bash
curl --request POST \
  --url https://YOUR_DOMAIN.okta.com/oauth2/default/v1/token \
  --header 'accept: application/json' \
  --header 'content-type: application/x-www-form-urlencoded' \
  --data 'grant_type=client_credentials&scope=openid' \
  --user 'CLIENT_ID:CLIENT_SECRET'
```

Or for user authentication:

```bash
curl --request POST \
  --url https://YOUR_DOMAIN.okta.com/oauth2/default/v1/token \
  --header 'accept: application/json' \
  --header 'content-type: application/x-www-form-urlencoded' \
  --data 'grant_type=password&username=YOUR_USERNAME&password=YOUR_PASSWORD&scope=openid profile email' \
  --user 'CLIENT_ID:CLIENT_SECRET'
```

#### Use the JWT Token

```bash
# Call protected API endpoint
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/protected
```

## Available Endpoints

### OIDC Endpoints (Browser-based)

| Endpoint | Method | Auth Required | Description |
|----------|--------|---------------|-------------|
| `/` | GET | No | Landing page with OIDC login link |
| `/oauth2/authorization/okta` | GET | No | Initiates OIDC flow (redirects to Okta) |
| `/home` | GET | Yes (OIDC) | Protected home page after OIDC login |
| `/userinfo` | GET | Yes (OIDC) | User information from OIDC UserInfo endpoint |
| `/idtoken` | GET | Yes (OIDC) | **ID Token claims** (core OIDC feature) |
| `/accesstoken` | GET | Yes (OIDC) | Access token information |
| `/logout` | GET | Yes (OIDC) | OIDC single logout |

### API Endpoints (JWT Token-based)

| Endpoint | Method | Auth Required | Description |
|----------|--------|---------------|-------------|
| `/api/protected` | GET | Yes (JWT) | Protected API endpoint |

## Project Structure

```
OktaJwtApp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/oktajwt/
│   │   │       ├── OktaJwtApplication.java       # Main application class
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java       # Security configuration
│   │   │       └── controller/
│   │   │           └── HomeController.java       # REST controllers
│   │   └── resources/
│   │       └── application.properties             # Configuration file
│   └── test/
└── pom.xml                                        # Maven dependencies
```

## How It Works

### OIDC Login Flow (OpenID Connect)
1. User accesses protected resource
2. Spring Security redirects to Okta OIDC authorization endpoint
3. User authenticates with Okta
4. Okta redirects back with authorization code
5. Application exchanges code for tokens:
   - **ID Token** (contains user identity claims)
   - **Access Token** (for API access)
   - **Refresh Token** (optional, for token renewal)
6. Spring Security validates the ID Token (signature, issuer, audience, expiration)
7. User information is extracted from ID Token claims
8. User is authenticated and can access protected resources

### JWT Validation Flow (for API endpoints)
1. Client sends request with JWT in Authorization header
2. Spring Security validates the JWT:
   - Verifies signature using Okta's public keys (JWKS)
   - Validates issuer matches Okta domain
   - Checks token hasn't expired
3. Extracts user information from token claims
4. Grants access to protected resources

### OIDC vs OAuth 2.0
- **OAuth 2.0** is for authorization (what you can access)
- **OIDC** adds authentication on top (who you are)
- OIDC returns an **ID Token** with user identity
- OIDC requires the **openid** scope

## Security Features

- **JWT Signature Validation**: Ensures tokens are signed by Okta
- **Token Expiration**: Validates tokens haven't expired
- **Issuer Validation**: Ensures tokens are from your Okta domain
- **Secure Configuration**: Uses OAuth2 best practices

## Troubleshooting

### Common Issues

1. **Redirect URI mismatch**
   - Ensure the redirect URI in Okta matches exactly: `http://localhost:8080/login/oauth2/code/okta`

2. **Invalid JWT Token**
   - Check that the issuer URI is correct
   - Verify the token hasn't expired
   - Ensure you're using the correct authorization server

3. **401 Unauthorized**
   - Verify your client ID and secret are correct
   - Check that the token is included in the Authorization header
   - Format: `Authorization: Bearer <token>`

### Enable Debug Logging

The application already has debug logging enabled in `application.properties`. Check the console for detailed security logs.

## Next Steps

- Add role-based authorization
- Implement refresh token handling
- Add custom claims validation
- Create a custom login page
- Add logout functionality
- Implement token caching

## Resources

- [Okta Developer Documentation](https://developer.okta.com/docs/)
- [Spring Security OAuth2](https://spring.io/guides/tutorials/spring-boot-oauth2/)
- [Spring Security JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
