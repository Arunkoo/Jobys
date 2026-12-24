package com.arun.jobys.config.security;

import com.arun.jobys.entity.JobysUser;
import com.arun.jobys.repository.JobysUserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JobysAuthenticationProvider implements AuthenticationProvider {
    private final JobysUserRepository jobysUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        Object credentials = authentication.getCredentials();

        if (username == null || username.isBlank() || credentials == null) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String rawPassword = authentication.getCredentials().toString();

        if (rawPassword.isEmpty()) {
            throw new BadCredentialsException("Invalid credentials");
        }

        JobysUser user = jobysUserRepository.readUserByEmail(username)
                .orElseThrow(()-> new BadCredentialsException("Invalid Credentials"));

        if(!passwordEncoder.matches(rawPassword, user.getPasswordHash())){
            throw new BadCredentialsException("Invalid Credentials");
        }

        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(user.getRole().getName())
        );
        return new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);

    }

    @Override
    public boolean supports(Class<?> authentication) {
        return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));
    }
}
