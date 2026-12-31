package com.pirimid.stocktradingapp.controller;


import com.pirimid.stocktradingapp.dto.UserCreateDTO;
import com.pirimid.stocktradingapp.dto.UserResponseDTO;
import com.pirimid.stocktradingapp.service.UserService;
import jakarta.websocket.server.PathParam;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "https://hoppscotch.io")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserCreateDTO user)
    {
        UserResponseDTO userResponse = userService.createUser(user);
        return ResponseEntity.ok().body(userResponse);
    }

    @GetMapping
    public ResponseEntity<?> getUsers()
    {
        List<UserResponseDTO> list = userService.getAllUsers();
        System.out.println(list);
        return ResponseEntity.ok().body(userService.getAllUsers());
    }


    @PostMapping("add-balance/{id}")
    public ResponseEntity<?> addBalance(@PathVariable("id") UUID id,@RequestBody BigDecimal amount)
    {
        return ResponseEntity.ok().body(userService.addBalance(id, amount));
    }




}
