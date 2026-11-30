package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.system.dao.UserDao;
import org.system.dto.Request.UserLoginRequest;
import org.system.dto.Request.UserRegistrationRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.LoginResponse;
import org.system.dto.ResponseDTO.UserResponse;
import org.system.exception.AuthException;
import org.system.exception.BusinessLogicException;
import org.system.exception.ResourcesException;
import org.system.exception.enums.AuthErrorCode;
import org.system.exception.enums.BusinessLogicErrorCode;
import org.system.exception.enums.ResourceErrorCode;
import org.system.model.User;
import org.system.service.Response.UserResponseEnum;
import org.system.util.BcryptUtil;
import org.system.util.JwtUtil;

@Service
public class UserService {

    private final UserDao userDao;

    @Value("${secret}")
    private String secret;

    @Autowired
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User getCurrentUser(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            throw AuthException.of(AuthErrorCode.UNAUTHORIZED);
        }
        try {
            String token = JwtUtil.decode(authHeader);
            JwtUtil.verify(token, secret);
            String account = JwtUtil.getString(token, "account");
            return userDao.findByAccount(account)
                    .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.USER_NOT_FOUND));
        } catch (ResourcesException e) {
            throw e;
        } catch (Exception e) {
            throw AuthException.of(AuthErrorCode.UNAUTHORIZED);
        }
    }

    public Response<UserResponse> registration(UserRegistrationRequest userRegistrationRequest) {
        if (userDao.findByAccount(userRegistrationRequest.getAccount()).isPresent()) {
            throw BusinessLogicException.of(BusinessLogicErrorCode.REGISTRATION_ACCOUNT_ALREADY_EXIST);
        }

        User user = new User();
        user.setAccount(userRegistrationRequest.getAccount());
        user.setUsername(userRegistrationRequest.getUsername());
        user.setPassword(BcryptUtil.genHashedPassword(userRegistrationRequest.getPassword()));
        UserResponse userResponse = new UserResponse(userDao.save(user));

        return new Response<>(UserResponseEnum.SUCCESSFULLY_REGISTER, userResponse);
    }

    public Response<LoginResponse> login(UserLoginRequest userLoginRequest) {
        User user = userDao.findByAccount(userLoginRequest.getAccount())
                .orElseThrow(() -> BusinessLogicException.of(BusinessLogicErrorCode.LOGIN_WRONG_ACCOUNT_OR_PASSWORD));

        if (!BcryptUtil.verify(userLoginRequest.getPassword(), user.getPassword())) {
            throw BusinessLogicException.of(BusinessLogicErrorCode.LOGIN_WRONG_ACCOUNT_OR_PASSWORD);
        }

        String token = JwtUtil.bearer(JwtUtil.sign(user, secret));
        LoginResponse loginResponse = new LoginResponse(new UserResponse(user), token);
        return new Response<>(UserResponseEnum.LOGIN_SUCCESS, loginResponse);
    }

    public Response<UserResponse> getUserProfile(User user) {
        User userDB = userDao.findById(user.getId()).orElse(user);
        return new Response<>(UserResponseEnum.SUCCESSFULLY_GET_PROFILE, new UserResponse(userDB));
    }
}