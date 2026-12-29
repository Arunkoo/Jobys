package com.arun.jobys.utils;

import com.arun.jobys.constants.ApplicationConstants;
import com.arun.jobys.entity.JobysUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtUtil {
    private final Environment env;

    public String generateJwtToken(Authentication authentication){
        String jwtToken = null;

        String Secret = env.getProperty(ApplicationConstants.JWT_SECRET_KEY,
                ApplicationConstants.JWT_SECRET_DEFAULT_VALUE);

        SecretKey secretKey = Keys.hmacShaKeyFor(Secret.getBytes(StandardCharsets.UTF_8));
        var fetchedUser = (JobysUser) authentication.getPrincipal();
        if(fetchedUser == null) return "No user";
        jwtToken = Jwts.builder()
                .issuer("Jobys")
                .subject("JWT Token")
                .claim("name", fetchedUser.getName())
                .claim("email", fetchedUser.getEmail())
                .claim("mobileNumber", fetchedUser.getMobileNumber())
                .claim("roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.joining(",")))
                .issuedAt(new java.util.Date())
                .expiration(new java.util.Date((
                        new java.util.Date().getTime() + 24 *60 *60 *1000
                        )))
                .signWith(secretKey)
                .compact();

        return jwtToken;
    };
}
