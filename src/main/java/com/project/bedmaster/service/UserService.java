package com.project.bedmaster.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.bedmaster.annotation.AuditLog;
import com.project.bedmaster.annotation.AuditStateChange;
import com.project.bedmaster.dto.LoginResponse;
import com.project.bedmaster.dto.UserAdminPatchRequest;
import com.project.bedmaster.dto.UserRequest;
import com.project.bedmaster.dto.UserResponse;
import com.project.bedmaster.entity.User;
import com.project.bedmaster.exception.UserNotFoundException;
import com.project.bedmaster.jwt.JwtUtils;
import com.project.bedmaster.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper;

    public UserService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            JwtUtils jwtUtils,
            AuthenticationManager authenticationManager,
            ObjectMapper objectMapper) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
        this.objectMapper = objectMapper;
    }

    // --- CREATE / AUTH (POST) ---

    @AuditLog(action = "SIGN_IN")
    public LoginResponse authenticate(UserRequest loginRequest) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
                        loginRequest.getPassword()));

        User user = userRepo.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new LoginResponse(jwtToken, user.getId(), userDetails.getUsername(), roles);
    }
    @AuditLog(action = "REGISTER")
    public UserResponse signup(UserRequest userRequest) {
        User user = new User(
                userRequest.getName(),
                passwordEncoder.encode(userRequest.getPassword()),
                userRequest.getRole(),
                userRequest.getEmail(),
                userRequest.getPhone()
        );

        user = userRepo.save(user);
        return new UserResponse(user.getName(), user.getRole(), user.getPhone(), user.getEmail());
    }

    // --- READ (GET) ---

    public List<UserResponse> getUser() {
        List<User> user = userRepo.findAll();
        return userRepo.findAll().stream()
                .map(u -> new UserResponse(u.getName(), u.getRole(), u.getPhone(), u.getEmail()))
                .collect(Collectors.toList());
    }
    public UserResponse getUserByEmail(String email) {
        User existingUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return new UserResponse(existingUser.getName(), existingUser.getRole(), existingUser.getPhone(), existingUser.getEmail());
    }
    public UserResponse getUser(Long id) throws UserNotFoundException {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return new UserResponse(user.getName(), user.getRole(), user.getPhone(), user.getEmail());
    }

    // --- UPDATE (PUT / PATCH) ---
    @AuditStateChange(action = "STATE_UPDATE")
    public UserResponse updateUsers(Long id, UserRequest userRequest) {
        User existingUser = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));

        existingUser.setName(userRequest.getName());
        existingUser.setRole(userRequest.getRole());
        existingUser.setEmail(userRequest.getEmail());
        existingUser.setPhone(userRequest.getPhone());

        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        existingUser = userRepo.save(existingUser);
        return new UserResponse(existingUser.getName(), existingUser.getRole(), existingUser.getPhone(), existingUser.getEmail());
    }

    @Transactional
    @AuditStateChange(action = "STATE_UPDATE")// Ready for your Aspect!
    public UserResponse applyAdminPatch(String email, UserAdminPatchRequest patchRequest) throws JsonMappingException {
        User existingUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.updateValue(existingUser, patchRequest);
        User user = userRepo.save(existingUser);
        return new UserResponse(user.getName(), user.getRole(), user.getPhone(), user.getEmail());
    }

    // --- DELETE ---
    @AuditLog(action = "DELETE_USER")
    public String deleteUsers(Long id) {
        if (userRepo.existsById(id)) {
            userRepo.deleteById(id);
            return "Success";
        }
        return "No user with " + id + " exist.";
    }
}