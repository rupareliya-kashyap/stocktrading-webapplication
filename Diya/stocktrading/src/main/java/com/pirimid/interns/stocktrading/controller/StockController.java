package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.service.StockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockController {
    private final StockService stockService;

    @PostMapping("/add")
    public ResponseEntity<Stock> addStock(@Valid @RequestBody CreateStockRequestDTO requestDTO)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.addStock(requestDTO));
    }

    @GetMapping("/{stockId}")
    public ResponseEntity<Stock> getStockById(@PathVariable UUID stockId)
    {
        return ResponseEntity.ok(stockService.findByStockId(stockId));
    }

    @GetMapping("/stockSymbol")
    public ResponseEntity<Stock> findByStockSymbol(@RequestParam @NotBlank String symbol)
    {
        return ResponseEntity.ok(stockService.findByStockSymbol(symbol));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Stock>> getAllStocks()
    {
        return ResponseEntity.ok(stockService.getAllStocks());
    }

    @GetMapping("/category")
    public ResponseEntity<List<Stock>> findByCategory(@RequestParam @NotBlank String category)
    {
        return ResponseEntity.ok(stockService.findByCategory(category));
    }
}
