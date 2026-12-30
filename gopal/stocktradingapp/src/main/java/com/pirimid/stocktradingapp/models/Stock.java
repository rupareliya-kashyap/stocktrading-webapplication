package com.pirimid.stocktradingapp.models;


import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
public class Stock extends BaseModel{
    private String companyName;
    private String category;
    private String symbol;
}
