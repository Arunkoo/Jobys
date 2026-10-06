package com.arun.jobys.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class jwtUtil {
    public String generateJwtToken(Authentication authentication){};
}
