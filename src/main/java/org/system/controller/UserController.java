package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.UserLoginRequest;
import org.system.dto.Request.UserRegistrationRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.LoginResponse;
import org.system.dto.ResponseDTO.UserResponse;
import org.system.model.User;
import org.system.service.UserService;

@RestController
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/auth/registration")
    public Response<UserResponse> registration(@RequestBody UserRegistrationRequest userRegistrationRequest) {
        return userService.registration(userRegistrationRequest);
    }

    @PostMapping("/auth/login")
    public Response<LoginResponse> login(@RequestBody UserLoginRequest userLoginRequest) {
        return userService.login(userLoginRequest);
    }

    @GetMapping("/profile")
    public Response<UserResponse> getUserProfile(@RequestHeader("Authorization") String authHeader) {
        User user = userService.getCurrentUser(authHeader);
        return userService.getUserProfile(user);
    }

}
