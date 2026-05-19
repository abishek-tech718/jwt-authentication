package com.abishek.authapi.controller;

import com.abishek.authapi.jwt.JwtUtil;
import com.abishek.authapi.model.User;
import com.abishek.authapi.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {

        User existingUser =
                userRepository.findByUsername(user.getUsername());

        if (existingUser != null &&
            passwordEncoder.matches(
                    user.getPassword(),
                    existingUser.getPassword()
            )) {

            return JwtUtil.generateToken(
                    existingUser.getUsername()
            );
        }

        return "Invalid Credentials";
    }

    @GetMapping("/users")
    public List<User> getUsers(
            @RequestHeader("Authorization") String token
    ) {

        String jwt = token.substring(7);

        String username = JwtUtil.getUsername(jwt);

        User user = userRepository.findByUsername(username);

        if (!user.getRole().equals("ADMIN")) {

            throw new RuntimeException("Access Denied");
        }

        return userRepository.findAll();
    }
}