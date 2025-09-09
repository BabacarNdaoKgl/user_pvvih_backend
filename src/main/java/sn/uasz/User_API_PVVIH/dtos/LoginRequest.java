package sn.uasz.User_API_PVVIH.dtos;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
