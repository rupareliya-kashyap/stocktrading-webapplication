package com.pirimid.models;


import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Stock extends BaseModel{
    private String companyName;
    private String category;
    private String symbol;
}
