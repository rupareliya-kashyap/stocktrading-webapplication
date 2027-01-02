package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.StockResponseDTO;
import com.pirimid.interns.stocktrading.event.StockCreatedEvent;
import com.pirimid.interns.stocktrading.exceptions.ResourceAlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.StockPriceService;
import com.pirimid.interns.stocktrading.service.StockService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {
    private final StockRepository stockRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final StockPriceService stockPriceService;

    @Transactional
    @Override
    public Stock addStock(CreateStockRequestDTO requestDTO) {
        Stock stock = CreateStockRequestDTO.to(requestDTO);

        if (stockRepository.existsByStockSymbol(stock.getStockSymbol())) {
            throw new ResourceAlreadyExistsException("Stock symbol already exists");
        }

        if (stockRepository.existsByCompanyName(stock.getCompanyName())) {
            throw new ResourceAlreadyExistsException("Company name already exists");
        }

        Stock savedStock = stockRepository.save(stock);
        eventPublisher.publishEvent(new StockCreatedEvent(savedStock));

        return savedStock;
    }

    @Override
    public Stock findByStockId(UUID stockId) {
        return stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));
    }

    @Override
    public Stock findByStockSymbol(String stockSymbol) {
        return stockRepository.findByStockSymbol(stockSymbol.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));
    }

    @Override
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    @Override
    public List<Stock> findByCategory(String category) {
        return stockRepository.findAllByCategoryIgnoreCase(category.trim());
    }

    @Override
    public StockResponseDTO getStockDetailsById(UUID stockId) {
        return toStockResponseDTO(findByStockId(stockId));
    }

    @Override
    public StockResponseDTO getStockDetailsBySymbol(String stockSymbol) {
        return toStockResponseDTO(findByStockSymbol(stockSymbol));
    }

    @Override
    public List<StockResponseDTO> getAllStockDetails() {
        return getAllStocks()
                .stream()
                .map(this::toStockResponseDTO)
                .toList();
    }

    @Override
    public List<StockResponseDTO> getStockDetailsByCategory(String category) {
        return findByCategory(category)
                .stream()
                .map(this::toStockResponseDTO)
                .toList();
    }

    private StockResponseDTO toStockResponseDTO(Stock stock) {
        BigDecimal currentPrice = stockPriceService
                .findCurrentPrice(stock.getStockSymbol())
                .orElse(null);

        return StockResponseDTO.from(stock, currentPrice);
    }
}
