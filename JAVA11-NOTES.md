# Java 11 Version Notes

This version of the application is configured for **Java 11**.

## Key Differences from Java 17 Version

### Dependencies:
- **Spring Boot**: 2.7.18 (instead of 3.2.0)
- **Okta Spring Boot Starter**: 2.1.7 (instead of 3.0.6)
- **Java Version**: 11 (instead of 17)

### Code Changes:
- Uses `antMatchers()` instead of `requestMatchers()` (Spring Security 5.x syntax)
- Uses `.jwt()` instead of `.jwt(jwt -> {})` for resource server configuration
- Compatible with `javax.*` packages (not `jakarta.*`)

## Requirements

- **Java 11** or higher
- **Maven 3.6+**
- **Okta Developer Account**

## Verify Java Version

```bash
java -version
```

Should show:
```
java version "11.x.x"
```

## Run the Application

```bash
# Clean and build
mvn clean install

# Run
mvn spring-boot:run
```

## Everything Else is the Same!

All features work identically:
- ✅ OIDC authentication
- ✅ JWT validation
- ✅ ID Token support
- ✅ Access Token handling
- ✅ OIDC logout

Refer to the main README.md for complete setup and usage instructions.
