package com.example.userauthservice.services;

import com.example.userauthservice.models.*;
import com.example.userauthservice.repo.RoleRepository;
import com.example.userauthservice.repo.SessionRepository;
import com.example.userauthservice.repo.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Slf4j
@Service
public class AuthService implements IAuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private SecretKey secretKey;

    @Override
    public User signUp(String userName, String email, String password, String phoneNo){
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()){
            throw new RuntimeException("Email already exist !!");
        }

        User newUser = new User();
        newUser.setUserName(userName);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setPhoneNo(phoneNo);

        Role role;
        Optional<Role> existingRole = roleRepository.findByRole(Roles.NON_ADMIN.name());
        if(existingRole.isPresent()) {
            role = existingRole.get();

        } else {
            role = new Role();
            role.setRole(Roles.NON_ADMIN.name());
            roleRepository.save(role);
        }

        List<Role> roleList = new ArrayList<>();
        roleList.add(role);
        newUser.setRoles(roleList);


        return userRepository.save(newUser);
    }

    @Override
    public Pair<User, String> login(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()){
            throw new RuntimeException("First SignUp !!");
        }

        User existingUser = user.get();
        if(existingUser.getStatus().equals(Status.IN_ACTIVE)){
            throw new RuntimeException("Please try with another Email Id");
        }

        if(!existingUser.getPassword().equals(password)){
            throw new RuntimeException("Invalid Credentials");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("user_id", existingUser.getId());
        List<String> roles = new ArrayList<>();
        for (Role role:existingUser.getRoles()) {
            roles.add(role.getRole());
        }

        claims.put("access", roles);
        claims.put("iat", System.currentTimeMillis()); // issued at
        claims.put("exp", (System.currentTimeMillis() + (9L * 60 * 60 * 1000)) / 1000); // exp time 9hrs
        claims.put("issued_by", "codesakha");

        // JWT token generator


        String token = Jwts.builder().claims(claims).signWith(secretKey).compact();


        UserSession userSession = new UserSession();
        userSession.setStatus(Status.ACTIVE);
        userSession.setUser(existingUser);
        userSession.setToken(token);
        sessionRepository.save(userSession);

        return new Pair<>(existingUser, token) ;
    }

    @Override
    public Boolean validateToken(String token) {
        try {
            Optional<UserSession> userSession = sessionRepository.findByToken(token);

            if(userSession.isEmpty()) {
                return false;
            }

            JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
            Claims claims = jwtParser.parseSignedClaims(token).getPayload();
            Long expiry = (Long) claims.get("exp");
            log.info("Expiry :", expiry);
            long currentTime = System.currentTimeMillis();
            log.info("Current time :", currentTime);
            if(currentTime < expiry) {
                sessionRepository.delete(userSession.get());
                return false;
            }

            return true;
        } catch (Exception exc){
            throw new RuntimeException("Token expired login again.");
        }
    }
}