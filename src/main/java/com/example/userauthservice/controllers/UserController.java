package com.example.userauthservice.controllers;

import com.example.userauthservice.dtos.UserDto;
import com.example.userauthservice.models.Role;
import com.example.userauthservice.models.User;
import com.example.userauthservice.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/id")
    public UserDto getUserById(Long id) {
        User user = userService.getUser(id);
        if(user != null) {
            return this.fromUserToDto(user);
        }
        return null;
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
