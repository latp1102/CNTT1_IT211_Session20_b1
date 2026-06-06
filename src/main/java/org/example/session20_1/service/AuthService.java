package org.example.session20_1.service;

import lombok.RequiredArgsConstructor;
import org.example.session20_1.model.constant.TokenType;
import org.example.session20_1.model.dto.request.LoginRequest;
import org.example.session20_1.model.dto.request.RefreshRequest;
import org.example.session20_1.model.dto.response.AuthResponse;
import org.example.session20_1.model.entity.Employee;
import org.example.session20_1.model.entity.Token;
import org.example.session20_1.repository.EmployeeRepository;
import org.example.session20_1.repository.TokenRepository;
import org.example.session20_1.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final EmployeeDetailsService employeeDetailsService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials", ex);
        }

        Employee employee = employeeRepository.findByUsername(request.getUsername()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        Token storedToken = tokenRepository.findByTokenValue(refreshToken)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token not found"));

        if (storedToken.isExpired() || storedToken.isRevoked() || storedToken.getTokenType() != TokenType.REFRESH) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid");
        }

        Employee employee = storedToken.getEmployee();
        UserDetails userDetails = employeeDetailsService.loadUserByUsername(employee.getUsername());
        if (!jwtService.isTokenValid(refreshToken, userDetails.getUsername())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid");
        }

        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthenticated");
        }

        Employee employee = employeeRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        List<Token> validTokens = tokenRepository.findAllByEmployeeId(employee.getId())
                .stream()
                .filter(token -> !token.isExpired() && !token.isRevoked())
                .map(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                    return token;
                })
                .toList();
        tokenRepository.saveAll(validTokens);
        SecurityContextHolder.clearContext();
    }

    private void saveToken(Employee employee, String tokenValue, TokenType tokenType) {
        Token token = Token.builder()
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .employee(employee)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }
}
