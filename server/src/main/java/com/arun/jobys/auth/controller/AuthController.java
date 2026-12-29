package com.arun.jobys.auth.controller;

import com.arun.jobys.constants.ApplicationConstants;
import com.arun.jobys.dto.LoginRequestDto;
import com.arun.jobys.dto.LoginResponseDto;
import com.arun.jobys.dto.RegisterRequestDto;
import com.arun.jobys.dto.UserDto;
import com.arun.jobys.entity.JobysUser;
import com.arun.jobys.entity.Role;
import com.arun.jobys.repository.JobysUserRepository;
import com.arun.jobys.repository.RoleRepository;
import com.arun.jobys.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.authentication.password.CompromisedPasswordDecision;
import org.springframework.security.core.AuthenticationException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final   AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final JobysUserRepository jobysUserRepository;
    private final RoleRepository roleRepository;
    private final CompromisedPasswordChecker compromisedPasswordChecker;

    @PostMapping(value = "/login/public", version = "1.0")
    public ResponseEntity<LoginResponseDto> login(@RequestBody  LoginRequestDto loginRequestDto){
        try{
            var authenticatedResult = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.username(),
                            loginRequestDto.password()
                    )
            );
            // also false when the principal is null
            if (!(authenticatedResult.getPrincipal() instanceof JobysUser loggedInUser)) {
                return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication failed");
            }
            //generating jwt token ...
            String token = jwtUtil.generateJwtToken(authenticatedResult);
            var userDto = new UserDto();
            BeanUtils.copyProperties(loggedInUser, userDto);
            userDto.setUserId(loggedInUser.getId());
            userDto.setRole(loggedInUser.getRole().getName());


            return ResponseEntity.status(HttpStatus.OK).body(
                            new LoginResponseDto(
                                    HttpStatus.OK.getReasonPhrase(),
                                    userDto, token
                            ));

        }catch (BadCredentialsException ex) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        } catch (AuthenticationException ex) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED,
                    "Authentication failed");
        } catch (Exception ex) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred");
        }

    }

    @PostMapping(value = "/register/public", version = "1.0")
    public ResponseEntity<?> register(@RequestBody  RegisterRequestDto registerRequestDto){
        Optional<JobysUser> existingUser = jobysUserRepository.
                readUserByMobileNumberOrEmail(registerRequestDto.mobileNumber(), registerRequestDto.email());
        //weak password check
        CompromisedPasswordDecision decision = compromisedPasswordChecker.
                check(registerRequestDto.password());
        if(decision.isCompromised()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).
                    body(Map.of("password", "Choose a strong password"));
        }


        if(existingUser.isPresent()){
            Map<String, String> errors = new HashMap<>();
            JobysUser user = existingUser.get();
            if(user.getEmail().equalsIgnoreCase(registerRequestDto.email())){
                errors.put("email", "user with this email already exists");
            }
            if(user.getMobileNumber().equalsIgnoreCase(registerRequestDto.mobileNumber())){
                errors.put("MobileNumber", "user with this mobile number already exists");
            }

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);

        }

        JobysUser jobysUser = new JobysUser();
        BeanUtils.copyProperties(registerRequestDto, jobysUser);
        jobysUser.setPasswordHash(passwordEncoder.encode(registerRequestDto.password()));
        Role role = roleRepository.findRoleByName(ApplicationConstants.ROLE_OF_USER).orElseThrow(
                ()-> new IllegalArgumentException("Role not found: " + ApplicationConstants.ROLE_OF_USER)
        );
        jobysUser.setRole(role);
        jobysUserRepository.save(jobysUser);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    private ResponseEntity<LoginResponseDto> buildErrorResponse(HttpStatus status, String message){
        return ResponseEntity.status(status).body(new LoginResponseDto(message, null, null));
    }
}
