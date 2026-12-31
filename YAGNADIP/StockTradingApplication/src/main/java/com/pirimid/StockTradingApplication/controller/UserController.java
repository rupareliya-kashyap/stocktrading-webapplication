package com.pirimid.StockTradingApplication.controller;

import com.pirimid.StockTradingApplication.dto.AddFundsRequest;
import com.pirimid.StockTradingApplication.dto.CreateUserRequest;
import com.pirimid.StockTradingApplication.dto.UserResponce;
import com.pirimid.StockTradingApplication.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;


@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "https://hoppscotch.io/")
public class UserController {
    private final UserService userService;
    public UserController(@Autowired UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String hello() {
        return "Hello World";
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponce> registerUser(@RequestBody CreateUserRequest createUserRequest) {
        UserResponce userResponce = userService.createUser(createUserRequest);
        return new ResponseEntity<>(userResponce, HttpStatus.OK);
    }
    @PostMapping("/addFunds/{userId}")
    public ResponseEntity<BigDecimal> addFunds(@PathVariable UUID userId, @RequestBody AddFundsRequest addFundsRequest) {
        BigDecimal funds = userService.increaseFunds(userId, addFundsRequest.getAmount());
        return new ResponseEntity<>(funds, HttpStatus.OK);
    }
}
