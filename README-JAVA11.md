# Spring Boot Okta OIDC Application - Java 11 Version

A Spring Boot application that implements **OpenID Connect (OIDC)** authentication with Okta, handles OAuth2 login redirects, and validates JWT tokens.

**Java Version: 11**  
**Spring Boot Version: 2.7.18**

## Features

- ✅ **OIDC Authentication** with Okta redirect
- ✅ **ID Token** validation and claims extraction
- ✅ **Access Token** management
- ✅ **UserInfo Endpoint** integration
- ✅ **OIDC Logout** (single sign-out)
- ✅ **JWT token validation** for API endpoints
- ✅ Both browser-based OIDC login and API token authentication
- ✅ **Java 11 Compatible**

## Prerequisites

- **Java 11** (not Java 17!)
- Maven 3.6+
- An Okta developer account

## Check Your Java Version

```bash
# Check Java version
java -version

# Should show something like:
# openjdk version "11.0.x"
```

If you have Java 17 and need Java 11:
- Download Java 11 from https://adoptium.net/temurin/releases/?version=11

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
2. Click the "login with OIDC" link
3. You'll be redirected to Okta's login page
4. Enter your Okta credentials
5. After successful authentication, you'll be redirected back to `/home`

### 2. Protected Endpoints

Once logged in via browser:
- `GET /home` - Returns welcome message with user info
- `GET /userinfo` - Returns detailed user information
- `GET /idtoken` - Returns ID Token claims (OIDC specific)
- `GET /accesstoken` - Returns access token information

### 3. API Endpoints with JWT Token

For API access, you need to get a JWT token first.

#### Get a JWT Token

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

## Java 11 vs Java 17 Differences

This version is specifically built for **Java 11** with the following changes:

### Version Changes:
- **Spring Boot**: 2.7.18 (instead of 3.2.0)
- **Java**: 11 (instead of 17)
- **Okta Spring Boot Starter**: 2.1.7 (instead of 3.0.6)

### Code Changes:
- Uses old Spring Security configuration syntax:
  ```java
  .authorizeRequests()           // Instead of .authorizeHttpRequests()
  .antMatchers("/")              // Instead of .requestMatchers("/")
  .oauth2Login()                 // Method chaining style
  ```

### Why Java 11?
- Many enterprises still use Java 11 (LTS)
- Spring Boot 2.7.x is the last version supporting Java 11
- Full compatibility with older systems

## Project Structure

```
OktaJwtApp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/oktajwt/
│   │   │       ├── OktaJwtApplication.java       # Main application class
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java       # Security configuration (Java 11 syntax)
│   │   │       ├── controller/
│   │   │       │   └── HomeController.java       # REST controllers
│   │   │       └── util/
│   │   │           └── JwtVerifier.java          # Manual JWT verification utility
│   │   └── resources/
│   │       └── application.properties             # Configuration file
│   └── test/
└── pom.xml                                        # Maven dependencies (Java 11)
```

## Troubleshooting

### Common Issues:

1. **Wrong Java version**
   ```bash
   # Check Java version
   java -version
   
   # Should be Java 11, not 17 or 8
   ```

2. **"invalid_client" error**
   - Check that the client ID and secret are correct
   - Verify credentials are for the correct Okta environment

3. **Redirect URI mismatch**
   - Ensure the redirect URI in Okta matches exactly: `http://localhost:8080/login/oauth2/code/okta`

4. **Token validation fails**
   - Verify `issuer-uri` matches your Okta domain
   - Check that the token hasn't expired
   - Ensure clock is synchronized

## Migration to Java 17

If you want to upgrade to Java 17 in the future:
1. Update `<java.version>` to `17` in pom.xml
2. Update Spring Boot parent to `3.2.0`
3. Update Okta starter to `3.0.6`
4. Update SecurityConfig to use new Spring Security 6.x syntax

## Resources

- [OpenID Connect Specification](https://openid.net/connect/)
- [Okta Developer Documentation](https://developer.okta.com/docs/)
- [Spring Security OAuth2 (5.x)](https://docs.spring.io/spring-security/reference/5.8/servlet/oauth2/index.html)
- [Spring Boot 2.7 Documentation](https://docs.spring.io/spring-boot/docs/2.7.x/reference/html/)

## Summary

This is a **Java 11 compatible** version of the Spring Boot Okta OIDC application. The main differences from the Java 17 version are:
- Spring Boot 2.7.18 (instead of 3.x)
- Spring Security 5.x syntax (instead of 6.x)
- Compatible with Java 11 LTS

Everything else works the same way!
