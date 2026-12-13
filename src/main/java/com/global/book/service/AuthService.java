package com.global.book.service;

import com.global.book.dto.AuthResponseDto;
import com.global.book.dto.LoginRequestDto;
import com.global.book.dto.RefreshTokenRequestDto;
import com.global.book.dto.RegisterRequestDto;
import com.global.book.entity.AppUser;
import com.global.book.entity.RefreshToken;
import com.global.book.entity.Role;
import com.global.book.mapper.AuthMapper;
import com.global.book.repository.RoleRepo;
import com.global.book.repository.UserRepo;
import com.global.book.security.JwtService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponseDto register(RegisterRequestDto dto) {
        if (userRepo.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + dto.getUsername());
        }

        String roleName = (dto.getRole() != null && !dto.getRole().isBlank())
                ? dto.getRole().toUpperCase()
                : "USER";

        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleName));

        AppUser user = authMapper.unMap(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(Set.of(role));

        userRepo.save(user);

        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        return new AuthResponseDto(accessToken, refreshToken.getToken());
    }

    public AuthResponseDto login(LoginRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );

        UserDetails user = userDetailsService.loadUserByUsername(dto.getUsername());
        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        return new AuthResponseDto(accessToken, refreshToken.getToken());
    }

    public AuthResponseDto refreshToken(RefreshTokenRequestDto dto) {
        RefreshToken refreshToken = refreshTokenService.findByToken(dto.getRefreshToken());
        refreshTokenService.verifyExpiration(refreshToken);

        AppUser user = refreshToken.getUser();
        String newAccessToken = jwtService.generateToken(user);

        return new AuthResponseDto(newAccessToken, refreshToken.getToken());
    }

    public void logout(RefreshTokenRequestDto dto) {
        refreshTokenService.deleteByToken(dto.getRefreshToken());
    }
}