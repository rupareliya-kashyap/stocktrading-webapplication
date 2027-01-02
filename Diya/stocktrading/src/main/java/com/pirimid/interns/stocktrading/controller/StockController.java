package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.StockResponseDTO;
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
    public ResponseEntity<StockResponseDTO> getStockById(@PathVariable UUID stockId)
    {
        return ResponseEntity.ok(stockService.getStockDetailsById(stockId));
    }

    @GetMapping("/stockSymbol")
    public ResponseEntity<StockResponseDTO> findByStockSymbol(@RequestParam @NotBlank String symbol)
    {
        return ResponseEntity.ok(stockService.getStockDetailsBySymbol(symbol));
    }

    @GetMapping("/all")
    public ResponseEntity<List<StockResponseDTO>> getAllStocks()
    {
        return ResponseEntity.ok(stockService.getAllStockDetails());
    }

    @GetMapping("/category")
    public ResponseEntity<List<StockResponseDTO>> findByCategory(@RequestParam @NotBlank String category)
    {
        return ResponseEntity.ok(stockService.getStockDetailsByCategory(category));
    }
}
