package com.example.userauthservice.dtos;

import lombok.Data;

@Data
public class SignUpRequestDto {
    private String userName;
    private String email;
    private String password;
    private String rePassword;
    private String phoneNo;
}
