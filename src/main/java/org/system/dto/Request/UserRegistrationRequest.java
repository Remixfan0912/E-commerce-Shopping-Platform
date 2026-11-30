package org.system.dto.Request;

import lombok.Data;

@Data
public class UserRegistrationRequest {

    private String account;
    private String password;
    private String username;

}
