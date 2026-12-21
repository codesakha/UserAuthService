package com.example.userauthservice.controllers;

import com.example.userauthservice.dtos.LoginRequestDto;
import com.example.userauthservice.dtos.SignUpRequestDto;
import com.example.userauthservice.dtos.UserDto;
import com.example.userauthservice.dtos.ValidateTokenDto;
import com.example.userauthservice.models.Role;
import com.example.userauthservice.models.User;
import com.example.userauthservice.services.IAuthService;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/user")
public class AuthController {
    @Autowired
    private IAuthService authService;

    @PostMapping("/signUp")
    public ResponseEntity<UserDto> signUp(@RequestBody SignUpRequestDto requestDto) {
        User user = authService.signUp(requestDto.getUserName(), requestDto.getEmail(), requestDto.getPassword(), requestDto.getPhoneNo());
        UserDto dto = fromUserToDto(user);

        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody LoginRequestDto requestDto){
        Pair<User, String> userPair = authService.login(requestDto.getEmail(), requestDto.getPassword());
        UserDto dto = fromUserToDto(userPair.a);

        return ResponseEntity
            .ok()
            .header(HttpHeaders.SET_COOKIE, "Bearer="+userPair.b)
            .body(dto);
    }

    @PostMapping("/validateToken")
    public Boolean validateToken(@RequestBody ValidateTokenDto dto){
        return authService.validateToken(dto.getToken());
    }

    private UserDto fromUserToDto(User user){
        UserDto dto = new UserDto();
        dto.setUserName(user.getUserName());
        dto.setEmail(user.getEmail());
        dto.setId(user.getId());
        List<String> roles = new ArrayList<>();

        for(Role role: user.getRoles()){
            roles.add(role.getRole());
        }
        dto.setRoles(roles);
        return dto;
    }
}