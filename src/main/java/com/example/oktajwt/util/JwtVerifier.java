package com.example.oktajwt.util;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.Date;

/**
 * Manual JWT verification utility using Okta's public keys from JWKS endpoint
 * 
 * NOTE: Spring Security does this automatically! This is just for demonstration.
 */
@Component
public class JwtVerifier {

    private static final String JWKS_URL = "https://your-domain.okta.com/oauth2/default/v1/keys";

    /**
     * Manually verify a JWT token using Okta's public key
     */
    public boolean verifyToken(String tokenString) {
        try {
            // 1. Parse the JWT
            SignedJWT signedJWT = SignedJWT.parse(tokenString);
            
            // 2. Get the Key ID (kid) from JWT header
            String keyId = signedJWT.getHeader().getKeyID();
            
            // 3. Fetch the public key from Okta's JWKS endpoint
            JWKSet jwkSet = JWKSet.load(new URL(JWKS_URL));
            JWK jwk = jwkSet.getKeyByKeyId(keyId);
            
            if (jwk == null) {
                System.err.println("No matching key found for kid: " + keyId);
                return false;
            }
            
            // 4. Convert JWK to RSA public key
            RSAKey rsaKey = (RSAKey) jwk;
            
            // 5. Create verifier with the public key
            JWSVerifier verifier = new RSASSAVerifier(rsaKey);
            
            // 6. Verify the signature
            boolean signatureValid = signedJWT.verify(verifier);
            
            if (!signatureValid) {
                System.err.println("Invalid signature");
                return false;
            }
            
            // 7. Verify expiration
            Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expirationTime != null && expirationTime.before(new Date())) {
                System.err.println("Token expired");
                return false;
            }
            
            // 8. Verify issuer (optional but recommended)
            String issuer = signedJWT.getJWTClaimsSet().getIssuer();
            if (!issuer.equals("https://your-domain.okta.com/oauth2/default")) {
                System.err.println("Invalid issuer: " + issuer);
                return false;
            }
            
            System.out.println("✅ Token verified successfully!");
            System.out.println("Subject: " + signedJWT.getJWTClaimsSet().getSubject());
            System.out.println("Issuer: " + signedJWT.getJWTClaimsSet().getIssuer());
            System.out.println("Expiration: " + signedJWT.getJWTClaimsSet().getExpirationTime());
            
            return true;
            
        } catch (Exception e) {
            System.err.println("Token verification failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get public key information from JWKS endpoint
     */
    public void printPublicKeys() {
        try {
            JWKSet jwkSet = JWKSet.load(new URL(JWKS_URL));
            
            System.out.println("Public Keys from Okta JWKS:");
            System.out.println("==========================");
            
            for (JWK key : jwkSet.getKeys()) {
                System.out.println("Key ID (kid): " + key.getKeyID());
                System.out.println("Algorithm: " + key.getAlgorithm());
                System.out.println("Key Type: " + key.getKeyType());
                System.out.println("Use: " + key.getKeyUse());
                
                if (key instanceof RSAKey) {
                    RSAKey rsaKey = (RSAKey) key;
                    System.out.println("Modulus (n): " + rsaKey.getModulus());
                    System.out.println("Exponent (e): " + rsaKey.getPublicExponent());
                }
                System.out.println("---");
            }
            
        } catch (Exception e) {
            System.err.println("Failed to fetch public keys: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
