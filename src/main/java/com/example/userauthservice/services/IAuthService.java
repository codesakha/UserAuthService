package com.example.userauthservice.services;


import com.example.userauthservice.models.User;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.stereotype.Service;

@Service
public interface IAuthService {
    User signUp(String userName, String email, String password, String phoneNo);
    Pair<User, String> login(String email, String password);
    Boolean validateToken(String token);

}
