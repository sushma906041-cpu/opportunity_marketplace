package main.java.com.platform.ecom.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;
import java.util.HashMap;

import static java.security.KeyRep.Type.SECRET;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMillis) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(String username) {

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30))
                .addClaims(new HashMap<>())
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }


    //verify using token
    public Claims verifySignatureAndExtractClaims(String token){
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseClaimsJws(token)
                .getPayload();
    }

    //check valid token
    public boolean isTokenValid(
            String token,
            UserDetails userDetails
    ) {
        String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && extractAllClaims(token)
                .getExpiration()
                .after(new Date())
                && userDetails.isEnabled()
                && userDetails.isCredentialsNonExpired();
    }

    //extract claims
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    //method to extarct username
    public String extractUsername(String token){
        return verifySignatureAndExtractClaims(token).getSubject();
    }

    //getExpiration
    public Date getExpiration(String token){
        return verifySignatureAndExtractClaims(token).getExpiration();
    }
}
