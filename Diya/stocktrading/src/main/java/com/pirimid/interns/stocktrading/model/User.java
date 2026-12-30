package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Getter
    private UUID userId;

    @Getter
    @Column(nullable = false, unique = true)
    @NotNull
    private String username;

    @NotNull
    @Column(nullable = false)
    private String password;

    @Getter
    @Setter
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal availableFunds;

    public User(String username,String password)
    {
        this.username = Objects.requireNonNull(username,"Enter valid username");
        this.password = Objects.requireNonNull(password,"Enter valid password");
        this.availableFunds = BigDecimal.ZERO;
    }

}