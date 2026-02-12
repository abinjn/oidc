# Quick Start Guide - Java 11 Version

## Prerequisites

**Java 11** (NOT Java 17!)

```bash
# Check your Java version
java -version

# Should show: openjdk version "11.0.x"
```

## Setup Steps

1. **Get Okta Credentials**
   - Sign up at https://developer.okta.com/signup/
   - Create a new Web Application
   - Note: Client ID, Client Secret, and Okta Domain

2. **Configure the Application**
   Edit `src/main/resources/application.properties`:
   ```
   okta.oauth2.issuer=https://YOUR_DOMAIN.okta.com/oauth2/default
   okta.oauth2.client-id=YOUR_CLIENT_ID
   okta.oauth2.client-secret=YOUR_CLIENT_SECRET
   ```

3. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

4. **Test It**
   - Open: http://localhost:8080
   - Click login link
   - Sign in with Okta credentials

## Quick Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Package
mvn clean package
java -jar target/okta-jwt-app-0.0.1-SNAPSHOT.jar
```

## Test Endpoints

```bash
# Get JWT token (after getting it from Okta)
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/protected
```

## Important URLs

- App: http://localhost:8080
- Login: http://localhost:8080/oauth2/authorization/okta
- Okta Redirect URI (configure in Okta): http://localhost:8080/login/oauth2/code/okta
