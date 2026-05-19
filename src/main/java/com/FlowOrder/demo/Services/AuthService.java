package com.FlowOrder.demo.Services;

import com.FlowOrder.demo.DTO.AuthResDTO;
import com.FlowOrder.demo.DTO.RegisterRequest;
import com.FlowOrder.demo.Entity.CustomUserDetails;
import com.FlowOrder.demo.Entity.Roles;
import com.FlowOrder.demo.Entity.UserStatus;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Exceptions.BadRequestException;
import com.FlowOrder.demo.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JWTService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResDTO register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("User with email " + request.email() + " already exists");
        }

        Users user = new Users(
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                Roles.VIEWER,
                UserStatus.ACTIVE,
                request.fullName().trim()
        );

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResDTO login(String email, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email.trim().toLowerCase(), password)
            );
            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            Users user = userRepository.findByEmail(principal.getEmail())
                    .orElseThrow(() -> new BadRequestException("Authenticated user not found"));
            return buildAuthResponse(user);
        } catch (DisabledException ex) {
            throw new BadRequestException("User account is inactive");
        }
    }

    private AuthResDTO buildAuthResponse(Users user) {
        CustomUserDetails principal = new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getStatus() == UserStatus.ACTIVE,
                java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(user.getRole().name()))
        );

        return new AuthResDTO(
                jwtService.generateToken(principal),
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getStatus()
        );
    }
}
