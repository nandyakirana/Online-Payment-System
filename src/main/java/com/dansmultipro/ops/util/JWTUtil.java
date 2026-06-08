package com.dansmultipro.ops.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.sql.Timestamp;
import java.util.HashMap;
public class JWTUtil {
    public static String generateToken(String id, Timestamp timestamp, String roleCode) {
        var claims = new HashMap<String, Object>();
        claims.put("id", id);
        claims.put("exp", timestamp);
        claims.put("roleCode", roleCode);

        var secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode("CWGNTK+RKg+Dz3/2kx+/MJBFt46cYG2pTgksdke7ZTA="));
        var jwtBuilder = Jwts.builder().signWith(secretKey).setClaims(claims); //generate token ->authentication

        return jwtBuilder.compact();
    }

    public static Claims validateToken(String token){
        var secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode("CWGNTK+RKg+Dz3/2kx+/MJBFt46cYG2pTgksdke7ZTA="));
        try {
            return Jwts.parserBuilder().setSigningKey(secretKey)
                    .build().parseClaimsJws(token).getBody();
        } catch (ExpiredJwtException e){
            throw new RuntimeException("Token has expired");
        } catch (JwtException jx){
            throw new RuntimeException("Token has invalid");
        }
    }
}
