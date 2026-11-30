package org.system.dto.Request;

import lombok.Data;

@Data
public class UserLoginRequest {

    private String account;
    private String password;

}
