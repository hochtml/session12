package com.example.session10.security;

import com.example.session10.model.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtProvider {
    private final String secret = "huongcaoha1994";
    private final long tokenValiditySeconds = 3600000;
    private final long tokenExpirationSeconds = 86400000;

    public String generateToken(User user){
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + tokenValiditySeconds);
        Claims claims =  Jwts.claims().setSubject(user.getUsername());
        claims.put("role", user.getRole().toString());
        return Jwts
                .builder()
                .setClaims(claims)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512,secret)
                .compact();
    }

    public boolean validateToken(String token){
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody() != null;
    }

    public String getUsernameFromToken(String token){
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody().getSubject();
    }
}
