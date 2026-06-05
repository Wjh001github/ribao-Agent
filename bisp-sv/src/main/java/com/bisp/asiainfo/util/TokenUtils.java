package com.bisp.asiainfo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class TokenUtils {

    private static final String SECRET_KEY = "gongzuoribaodemiyaoaaaaaaa0c4f52a19b2d3e4f50a1b2c3d4e5f6a7b8c9d0e1f2a3b4c"; // 替换为实际的密钥
    private static final long EXPIRATION_TIME =  7 * 24 * 60 * 60 * 1000;

    public static String generateToken(String ntNumber) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("ntNumber", ntNumber);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(ntNumber)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }


    public static Claims validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody();

            return claims;
        } catch (Exception e) {
            return null;
        }
    }
}
