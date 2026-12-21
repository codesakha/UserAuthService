package com.example.userauthservice.dtos;

import com.example.userauthservice.models.Role;
import jakarta.persistence.ManyToMany;
import lombok.Data;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Data
public class UserDto {
    private Long id;
    private String userName;
    private String email;
    private List<String> roles = new ArrayList<>();
}
