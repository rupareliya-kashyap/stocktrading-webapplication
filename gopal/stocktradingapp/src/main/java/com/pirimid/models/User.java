package com.pirimid.models;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class User extends BaseModel{

    @Column(nullable = false, unique = true)
    private String mail;

    @Column(nullable = false)
    private String password;


    private String name;

    private BigDecimal balance;

    @OneToMany(mappedBy = "user")
    private List<StockOrder> stockOrders;

    @OneToMany(mappedBy = "user")
    private List<StockHolding> portfolio;

}
