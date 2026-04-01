package com.example.SecurityService.service;

import com.example.SecurityService.dto.LoginRequestDto;
import com.example.SecurityService.dto.LoginResponseDto;
import com.example.SecurityService.dto.RegistrationRequestDto;
import com.example.SecurityService.entity.User;
import com.example.SecurityService.enums.TokenType;
import com.example.SecurityService.exception.InvalidRefreshTokenException;
import com.example.SecurityService.exception.ResourceNotFoundException;
import com.example.SecurityService.repository.RoleRepository;
import com.example.SecurityService.repository.UserRepository;
import com.example.SecurityService.security.CustomUserDetailsService;
import com.example.SecurityService.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class AuthenticationService {

    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtUtil jwtUtil;

    public AuthenticationService(PasswordEncoder passwordEncoder, RoleRepository roleRepository, UserRepository userRepository, AuthenticationManager authenticationManager, CustomUserDetailsService customUserDetailsService, JwtUtil jwtUtil) {
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.jwtUtil = jwtUtil;
    }

    public String register(RegistrationRequestDto requestDto) {
        userRepository.save(
                new User(
                        null,
                        requestDto.getUsername(),
                        passwordEncoder.encode(requestDto.getPassword()),
                        requestDto.getRoles().stream()
                                .map(role -> roleRepository.findByRoleName(role)
                                        .orElseThrow(() -> new ResourceNotFoundException("Role: " + role + " doesn't exist!")))
                                .collect(Collectors.toSet())
                )
        );

        return requestDto.getUsername() + " Has been registered successfully";
    }

    public LoginResponseDto login(LoginRequestDto requestDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requestDto.getUsername(), requestDto.getUsername()));
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(requestDto.getUsername());
        return new LoginResponseDto(
                jwtUtil.generateAccessToken(userDetails),
                jwtUtil.generateRefreshToken(userDetails)
        );
    }

    public String refresh(String refreshToken) {

        if (jwtUtil.extractTokenType(refreshToken) == TokenType.REFRESH && jwtUtil.isTokenExpired(refreshToken)) {
            throw new InvalidRefreshTokenException("Either the token is expired or is not a refresh token");
        }

        return jwtUtil.generateAccessToken(
                customUserDetailsService.loadUserByUsername(
                                jwtUtil.extractUsername(refreshToken)));
    }

}
