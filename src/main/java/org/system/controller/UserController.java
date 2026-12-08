package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.UserRegistrationRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.UserResponse;
import org.system.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("")
    public Response<List<UserResponse>> listUsers() {
        return userService.listUsers();
    }

    @PostMapping("")
    public Response<UserResponse> createUser(@RequestBody UserRegistrationRequest request) {
        return userService.createUser(request);
    }
}
