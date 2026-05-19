package com.abishek.authapi.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.util.Date;

public class JwtUtil {

    private static final String SECRET_KEY =
            "mysecretkeymysecretkeymysecretkey12";

    public static String generateToken(String username) {

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + 1000 * 60 * 60
                        )
                )
                .signWith(
                        Keys.hmacShaKeyFor(
                                SECRET_KEY.getBytes()
                        ),
                        SignatureAlgorithm.HS256
                )
                .compact();
    }

    public static boolean validateToken(String token) {

        try {

            Jws<Claims> claims =
                    Jwts.parserBuilder()
                            .setSigningKey(
                                    Keys.hmacShaKeyFor(
                                            SECRET_KEY.getBytes()
                                    )
                            )
                            .build()
                            .parseClaimsJws(token);

            return true;

        } catch (Exception e) {

            return false;
        }
    }

    public static String getUsername(String token) {

        Claims claims =
                Jwts.parserBuilder()
                        .setSigningKey(
                                Keys.hmacShaKeyFor(
                                        SECRET_KEY.getBytes()
                                )
                        )
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

        return claims.getSubject();
    }
}