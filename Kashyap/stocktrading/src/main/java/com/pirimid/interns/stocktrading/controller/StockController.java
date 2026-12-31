package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.service.StockService;
import com.pirimid.interns.stocktrading.service.impl.StockStreamService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Validated
public class StockController {
    private final StockService stockService;
    private final StockStreamService stockStreamService;

    @PostMapping
    public ResponseEntity<Stock> createStock(@RequestBody @Valid CreateStockRequestDTO request) {
        Stock createdStock = stockService.createStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStock);
    }

    @GetMapping("/{stockId}")
    public ResponseEntity<Stock> getStock(@PathVariable UUID stockId) {
        Stock stock = stockService.findById(stockId);
        return ResponseEntity.ok(stock);
    }

    @GetMapping
    public ResponseEntity<Stock> getStockByCode(@RequestParam @NotBlank String stockCode) {
        Stock stock = stockService.findByStockCode(stockCode);
        return ResponseEntity.ok(stock);
    }

    @GetMapping(
            value = "/live",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter getLiveStockPrice(@RequestParam @NotBlank String stockCode) {
        String code = stockCode.trim().toUpperCase(Locale.ROOT);

        if (stockService.findByStockCode(code) == null) {
            throw new ResourceNotFoundException("Stock code not found");
        }

        return stockStreamService.subscribe(code);
    }
}
