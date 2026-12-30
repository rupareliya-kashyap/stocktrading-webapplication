package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.LiveStockResponseDTO;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.service.StockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Validated
public class StockController {
    private final StockService stockService;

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

    @GetMapping("/live")
    public ResponseEntity<LiveStockResponseDTO> getLiveStockPrice(@RequestParam @NotBlank String stockCode) {
        LiveStockResponseDTO response = stockService.getLiveStockPrice(stockCode);
        return ResponseEntity.ok(response);
    }
}
