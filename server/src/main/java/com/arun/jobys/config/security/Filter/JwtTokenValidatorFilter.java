
package com.arun.jobys.config.security.Filter;

import com.arun.jobys.constants.ApplicationConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RequiredArgsConstructor
public class JwtTokenValidatorFilter extends OncePerRequestFilter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Qualifier("publicPaths")
    private final List<String> publicPaths;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader(
                ApplicationConstants.JWT_HEADER
        );

        if (StringUtils.hasText(authHeader)) {

            try {

                // Check Bearer prefix
                if (!authHeader.startsWith("Bearer ")) {
                    throw new BadCredentialsException("Invalid Authorization header");
                }

                // Extract JWT token
                String jwt = authHeader.substring(7).trim();

                if (!StringUtils.hasText(jwt)) {
                    throw new BadCredentialsException("JWT token is empty");
                }

                Environment env = getEnvironment();

                String secret = env.getProperty(
                        ApplicationConstants.JWT_SECRET_KEY,
                        ApplicationConstants.JWT_SECRET_DEFAULT_VALUE
                );

                if (!StringUtils.hasText(secret)) {
                    throw new BadCredentialsException("JWT secret is missing");
                }

                SecretKey secretKey = Keys.hmacShaKeyFor(
                        secret.getBytes(StandardCharsets.UTF_8)
                );

                Claims claims = Jwts.parser()
                        .verifyWith(secretKey)
                        .build()
                        .parseSignedClaims(jwt)
                        .getPayload();

                // Extract username and roles
                String username = claims.get("username", String.class);
                String roles = claims.get("roles", String.class);

                if (!StringUtils.hasText(username)
                        || !StringUtils.hasText(roles)) {
                    throw new BadCredentialsException("Required JWT claims are missing");
                }

                Authentication authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                AuthorityUtils.commaSeparatedStringToAuthorityList(roles)
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

            } catch (ExpiredJwtException exception) {

                SecurityContextHolder.clearContext();

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token Expired");
                return;

            } catch (Exception exception) {

                SecurityContextHolder.clearContext();

                throw new BadCredentialsException("Invalid Token received!");
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        return publicPaths.stream().anyMatch(publicPath ->
                pathMatcher.match(publicPath, path)
        );
    }
}
