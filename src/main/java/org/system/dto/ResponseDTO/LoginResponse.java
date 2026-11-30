package org.system.dto.ResponseDTO;

import lombok.Data;

@Data
public class LoginResponse {

    private UserResponse userResponse;
    private String token;

    public LoginResponse(UserResponse userResponse, String token){
        this.userResponse = userResponse;
        this.token = token;
    }

}
