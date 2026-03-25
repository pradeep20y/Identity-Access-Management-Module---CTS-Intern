package com.project.bedmaster.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.project.bedmaster.dto.LoginResponse;
import com.project.bedmaster.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.bedmaster.dto.UserRequest;
import com.project.bedmaster.dto.UserResponse;
import com.project.bedmaster.entity.User;
import com.project.bedmaster.repository.UserRepo;

@Service
public class UserService {

    @Autowired
    public UserRepo userRepo;

    @Autowired
    public PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    public LoginResponse authenticate(UserRequest loginRequest) {

        Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
                            loginRequest.getPassword()));

        Optional<User> opUser = userRepo.findByEmail(loginRequest.getEmail());
        if (opUser.isEmpty()){
            throw new UsernameNotFoundException("user not found");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new LoginResponse(jwtToken,opUser.get().getId(),userDetails.getUsername(), roles);
    }

    public UserResponse signup(UserRequest userRequest) {
        System.out.println("UserResponse working -> signup");
        User user = new User(userRequest.getName(), passwordEncoder.encode(userRequest.getPassword()),
                userRequest.getRole(),userRequest.getEmail(),userRequest.getPhone());

        user = userRepo.save(user);
        return new UserResponse(user.getName(), user.getRole(),user.getPhone(), user.getEmail());

    }

    public List<User> getUser() {
        List<User> users = userRepo.findAll();
        return users;
    }

//    public UserResponse createUser(UserRequest UserRequest) {
//        User user = new User(UserRequest.user, passwordEncoder.encode(UserRequest.getPassword()), UserRequest.role);
//        user = userRepo.save(user);
//        return new UserResponse(user.getUser(), user.getRole());
//    }

    public UserResponse updateUsers(Integer id, UserRequest userRequest) {
        User existingUser = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));

        // Update fields
        existingUser.setName(userRequest.getName());
        existingUser.setRole(userRequest.getRole());
        existingUser.setEmail(userRequest.getEmail());
        existingUser.setPhone(userRequest.getPhone());
        if (!userRequest.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }
        existingUser = userRepo.save(existingUser);
        return new UserResponse(existingUser.getName(), existingUser.getRole(),existingUser.getPhone(), existingUser.getEmail());
    }

    public String deleteUsers(Integer id) {
        if (userRepo.existsById(id))
            userRepo.deleteById(id);
        else return "No user with " + id + " exist.";
        return "Success";
    }

    public User getUser(Integer id) {
        Optional<User> user = userRepo.findById(id);
        return user.orElse(null);
    }


}
