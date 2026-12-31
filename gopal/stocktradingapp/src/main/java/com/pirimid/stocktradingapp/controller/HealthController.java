package com.pirimid.stocktradingapp.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "https://hoppscotch.io")
public class HealthController {

    @RequestMapping
    String health() {
        return "OK";
    }
}
