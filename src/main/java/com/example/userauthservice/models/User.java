package com.example.userauthservice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
public class User extends BaseModel {
    private String userName;
    private String email;
    private String password;
    private String phoneNo;

    @ManyToMany
    private List<Role> roles = new ArrayList<>();
}