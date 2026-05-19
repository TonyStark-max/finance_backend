package com.FlowOrder.demo.Services;

import com.FlowOrder.demo.DTO.CreateUserRequest;
import com.FlowOrder.demo.DTO.UpdateUserRoleRequest;
import com.FlowOrder.demo.DTO.UpdateUserStatusRequest;
import com.FlowOrder.demo.DTO.UserResponse;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Exceptions.BadRequestException;
import com.FlowOrder.demo.Exceptions.ResourceNotFoundException;
import com.FlowOrder.demo.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new BadRequestException("User with email " + request.email() + " already exists");
        }

        Users user = new Users(
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                request.role(),
                request.status(),
                request.fullName().trim()
        );
        userRepository.save(user);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Integer userId) {
        return toResponse(getUserEntity(userId));
    }

    @Transactional
    public UserResponse updateRole(Integer userId, UpdateUserRoleRequest request) {
        Users user = getUserEntity(userId);
        user.updateRole(request.role());
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateStatus(Integer userId, UpdateUserStatusRequest request) {
        Users user = getUserEntity(userId);
        user.updateStatus(request.status());
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public Users getUserEntity(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }

    @Transactional(readOnly = true)
    public Users getUserByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));
    }

    private UserResponse toResponse(Users user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
