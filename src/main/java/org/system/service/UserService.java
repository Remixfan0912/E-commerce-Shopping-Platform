package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.system.dao.UserDao;
import org.system.dto.Request.UserRegistrationRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.UserResponse;
import org.system.exception.ApiException;
import org.system.model.User;

import java.util.List;

@Service
public class UserService {

    private final UserDao userDao;

    @Autowired
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User getUserOrThrow(String userId) {
        return userDao.findById(userId)
                .orElseThrow(() -> ApiException.notFound("找不到使用者: " + userId));
    }

    public Response<List<UserResponse>> listUsers() {
        List<UserResponse> users = userDao.findAll().stream()
                .map(UserResponse::new)
                .toList();
        return Response.ok("成功取得使用者列表", users);
    }

    public Response<UserResponse> createUser(UserRegistrationRequest request) {
        if (userDao.findByAccount(request.getAccount()).isPresent()) {
            throw ApiException.badRequest("帳號已存在");
        }

        User user = new User();
        user.setAccount(request.getAccount());
        user.setUsername(request.getUsername());
        User saved = userDao.save(user);

        return Response.ok("成功建立使用者", new UserResponse(saved));
    }
}