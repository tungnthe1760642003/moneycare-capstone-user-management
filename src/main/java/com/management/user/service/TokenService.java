package com.management.user.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    @Autowired
    private JwtProperties jwtProperties;

    public DecodedJWT getDecodedJWT(String token) {
        final JWTVerifier jwtVerifier = JWT
                .require(Algorithm.HMAC256(jwtProperties.getSecretKey().getBytes()))
                .withIssuer(jwtProperties.getIssuer())   // 👈 khớp với JwtTokenManager
                .acceptLeeway(60)                        // (tuỳ chọn) clock skew 60s giống bên kia
                .build();
        return jwtVerifier.verify(token);
    }
}
