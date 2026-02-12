# Okta Public Key Verification Guide

## Where to Get Okta's Public Keys

### 1. JWKS Endpoint (JSON Web Key Set)

**URL Format:**
```
https://{yourOktaDomain}/oauth2/default/v1/keys
```

**Your Specific URL:**
```
https://dev-12345678.okta.com/oauth2/default/v1/keys
```

### 2. Test the JWKS Endpoint

```bash
# Fetch public keys
curl https://dev-12345678.okta.com/oauth2/default/v1/keys | jq

# Or without jq
curl https://dev-12345678.okta.com/oauth2/default/v1/keys
```

**Response Example:**
```json
{
  "keys": [
    {
      "kty": "RSA",
      "alg": "RS256",
      "kid": "FzgK3wYMCkvOsGPkJvRwxyz123",
      "use": "sig",
      "e": "AQAB",
      "n": "xGOr-H7A...very-long-modulus...kQ3w"
    }
  ]
}
```

### Key Fields Explained:

- **kty** (Key Type): "RSA" - Uses RSA algorithm
- **alg** (Algorithm): "RS256" - RSA with SHA-256
- **kid** (Key ID): Unique identifier for this key
- **use**: "sig" - Used for signature verification
- **e** (Exponent): Public exponent (usually "AQAB" = 65537)
- **n** (Modulus): The public key modulus (large number)

## How Spring Security Uses These Keys

### Automatic Process:

1. **Discovery** - Spring Security reads your `issuer-uri` configuration
2. **OIDC Discovery** - Fetches `/.well-known/openid-configuration`
3. **JWKS URI** - Extracts the `jwks_uri` from discovery document
4. **Key Fetching** - Downloads public keys from JWKS endpoint
5. **Caching** - Caches keys for performance
6. **Verification** - Uses keys to verify JWT signatures
7. **Rotation** - Automatically handles key rotation

### Configuration (Already in your app):

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://dev-12345678.okta.com/oauth2/default
```

This single line makes Spring Security:
- ✅ Find the JWKS endpoint automatically
- ✅ Download public keys
- ✅ Verify all JWT tokens
- ✅ Handle key rotation

## OIDC Discovery Document

### Find All Endpoints:

```bash
curl https://dev-12345678.okta.com/oauth2/default/.well-known/openid-configuration | jq
```

**Important Endpoints in Response:**
```json
{
  "issuer": "https://dev-12345678.okta.com/oauth2/default",
  "authorization_endpoint": "https://dev-12345678.okta.com/oauth2/default/v1/authorize",
  "token_endpoint": "https://dev-12345678.okta.com/oauth2/default/v1/token",
  "userinfo_endpoint": "https://dev-12345678.okta.com/oauth2/default/v1/userinfo",
  "jwks_uri": "https://dev-12345678.okta.com/oauth2/default/v1/keys",
  "end_session_endpoint": "https://dev-12345678.okta.com/oauth2/default/v1/logout"
}
```

## Manual JWT Verification (Step-by-Step)

### Step 1: Get a JWT Token

```bash
# Login via browser and get token from /accesstoken endpoint
# OR use Okta API:

curl -X POST "https://dev-12345678.okta.com/oauth2/default/v1/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "username=your-email@example.com" \
  -d "password=your-password" \
  -d "scope=openid profile email" \
  -u "CLIENT_ID:CLIENT_SECRET"
```

### Step 2: Decode JWT (to see structure)

Go to https://jwt.io and paste your token

**JWT Structure:**
```
HEADER.PAYLOAD.SIGNATURE
```

**Header Example:**
```json
{
  "alg": "RS256",
  "kid": "FzgK3wYMCkvOsGPkJvRwxyz123"
}
```

### Step 3: Get Public Key for This Token

```bash
# The 'kid' in JWT header tells you which key to use
# Fetch all keys:
curl https://dev-12345678.okta.com/oauth2/default/v1/keys

# Find the key with matching 'kid'
```

### Step 4: Verify Signature

The signature is created like this:
```
SIGNATURE = RSA_SHA256(
  base64(HEADER) + "." + base64(PAYLOAD),
  PRIVATE_KEY  # Okta has this
)
```

To verify:
```
VERIFY = RSA_VERIFY(
  base64(HEADER) + "." + base64(PAYLOAD),
  SIGNATURE,
  PUBLIC_KEY  # From JWKS endpoint
)
```

## Using Different Authorization Servers

Okta supports multiple authorization servers:

### Default Authorization Server:
```
https://dev-12345678.okta.com/oauth2/default
JWKS: https://dev-12345678.okta.com/oauth2/default/v1/keys
```

### Custom Authorization Server:
```
https://dev-12345678.okta.com/oauth2/custom-auth-server
JWKS: https://dev-12345678.okta.com/oauth2/custom-auth-server/v1/keys
```

### Org Authorization Server (older):
```
https://dev-12345678.okta.com
JWKS: https://dev-12345678.okta.com/oauth2/v1/keys
```

## Testing Public Key Verification

### Method 1: Using Your Application

Add this endpoint to test manual verification:

```java
@GetMapping("/verify-token")
public Map<String, Object> verifyToken(@RequestParam String token) {
    boolean valid = jwtVerifier.verifyToken(token);
    
    Map<String, Object> response = new HashMap<>();
    response.put("valid", valid);
    return response;
}
```

### Method 2: Command Line (using Python)

```python
import requests
import jwt
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import rsa
from cryptography.hazmat.backends import default_backend

# 1. Fetch JWKS
jwks_url = "https://dev-12345678.okta.com/oauth2/default/v1/keys"
jwks = requests.get(jwks_url).json()

# 2. Get your JWT token
token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."

# 3. Decode header to get kid
header = jwt.get_unverified_header(token)
kid = header['kid']

# 4. Find matching public key
public_key = None
for key in jwks['keys']:
    if key['kid'] == kid:
        public_key = jwt.algorithms.RSAAlgorithm.from_jwk(json.dumps(key))
        break

# 5. Verify token
try:
    decoded = jwt.decode(
        token,
        public_key,
        algorithms=['RS256'],
        audience='api://default',
        issuer='https://dev-12345678.okta.com/oauth2/default'
    )
    print("✅ Token valid!")
    print(decoded)
except jwt.InvalidTokenError as e:
    print(f"❌ Invalid token: {e}")
```

## Key Rotation

Okta automatically rotates signing keys periodically for security.

**What happens:**
1. Okta generates new key pair
2. New key added to JWKS endpoint
3. Old key remains for a period (to verify existing tokens)
4. Old key eventually removed

**Your application handles this automatically** because Spring Security:
- Re-fetches keys when it encounters unknown `kid`
- Caches keys with expiration
- Falls back to JWKS endpoint on verification failure

## Security Best Practices

✅ **Always verify:**
- Signature (using public key)
- Issuer (`iss` claim)
- Audience (`aud` claim)
- Expiration (`exp` claim)
- Not Before (`nbf` claim, if present)

✅ **Use HTTPS** - JWKS endpoint must be HTTPS

✅ **Cache keys** - Don't fetch on every request

✅ **Handle rotation** - Support multiple active keys

❌ **Never:**
- Accept unsigned tokens
- Skip expiration check
- Trust tokens without verification
- Hardcode public keys (use JWKS endpoint)

## Quick Reference

| What | URL |
|------|-----|
| OIDC Discovery | `https://{domain}/oauth2/default/.well-known/openid-configuration` |
| JWKS Endpoint | `https://{domain}/oauth2/default/v1/keys` |
| Authorization | `https://{domain}/oauth2/default/v1/authorize` |
| Token Endpoint | `https://{domain}/oauth2/default/v1/token` |
| UserInfo | `https://{domain}/oauth2/default/v1/userinfo` |
| Logout | `https://{domain}/oauth2/default/v1/logout` |

## Summary

**The Short Answer:**
```bash
# Get public keys here:
https://your-domain.okta.com/oauth2/default/v1/keys
```

**The Even Shorter Answer:**
You don't need to manually fetch them! Spring Security does it automatically when you configure:
```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://your-domain.okta.com/oauth2/default
```

🎉 **Your application already does this!**
