package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.model.Stock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class FileStockPriceRepository implements StockPriceRepository {

    private static final String HEADER = "timestamp,price";

    private final Path directory;
    private final ConcurrentHashMap<String, Object> fileLocks = new ConcurrentHashMap<>();

    public FileStockPriceRepository(@Value("${stock.prices.dir:stock-prices}") String directoryPath) throws IOException {
        this.directory = Path.of(directoryPath);
        Files.createDirectories(this.directory);
    }

    private Path getFilePath(Stock stock) {
        String symbol = stock.getStockCode();

        if (!symbol.matches("[A-Z0-9._-]+")) {
            throw new IllegalArgumentException("Invalid stock symbol: " + symbol);
        }

        return directory.resolve(symbol.toLowerCase() + "_stock.txt");
    }

    private Object getLock(Stock stock) {
        return fileLocks.computeIfAbsent(
                stock.getStockCode(),
                key -> new Object()
        );
    }

    @Override
    public void savePrice(Stock stock, Instant timestamp, BigDecimal price) throws IOException {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Invalid stock price");
        }

        synchronized (getLock(stock)) {
            Path file = getFilePath(stock);

            if (Files.notExists(file) || Files.size(file) == 0) {
                Files.writeString(
                        file,
                        HEADER + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            }

            String record = timestamp + "," + price.toPlainString() + System.lineSeparator();

            Files.writeString(
                    file,
                    record,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        }
    }

    @Override
    public void savePrices(List<PriceEntry> entries) throws IOException {
        if (entries == null || entries.isEmpty()) {
            return;
        }

        Map<String, List<PriceEntry>> groupedByStock = new LinkedHashMap<>();
        for (PriceEntry entry : entries) {
            if (entry.price() == null || entry.price().signum() <= 0) {
                throw new IllegalArgumentException("Invalid stock price for " + entry.stock().getStockCode());
            }
            groupedByStock.computeIfAbsent(entry.stock().getStockCode(), key -> new ArrayList<>())
                    .add(entry);
        }

        for (List<PriceEntry> stockEntries : groupedByStock.values()) {
            Stock stock = stockEntries.get(0).stock();
            StringBuilder buffer = new StringBuilder();

            synchronized (getLock(stock)) {
                Path file = getFilePath(stock);
                if (Files.notExists(file) || Files.size(file) == 0) {
                    buffer.append(HEADER).append(System.lineSeparator());
                }
                for (PriceEntry entry : stockEntries) {
                    buffer.append(entry.timestamp())
                            .append(',')
                            .append(entry.price().toPlainString())
                            .append(System.lineSeparator());
                }
                Files.writeString(
                        file,
                        buffer.toString(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            }
        }
    }

    @Override
    public Optional<BigDecimal> getLatestPrice(Stock stock) throws IOException {
        synchronized (getLock(stock)) {
            Path file = getFilePath(stock);

            if (Files.notExists(file) || Files.size(file) == 0) {
                return Optional.empty();
            }

            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
                long pointer = raf.length() - 1;
                ByteArrayOutputStream lineBytes = new ByteArrayOutputStream();

                while (pointer >= 0) {
                    raf.seek(pointer);
                    int b = raf.read();

                    if (b == '\n' || b == '\r') {
                        Optional<BigDecimal> price = parsePriceLine(lineBytes);
                        if (price.isPresent()) {
                            return price;
                        }
                        lineBytes.reset();
                    } else {
                        lineBytes.write(b);
                    }

                    pointer--;
                }

                // Handle the first line if there is no preceding newline
                return parsePriceLine(lineBytes);
            }
        }
    }

    private Optional<BigDecimal> parsePriceLine(ByteArrayOutputStream reversedBytes) {
        if (reversedBytes.size() == 0) {
            return Optional.empty();
        }

        byte[] raw = reversedBytes.toByteArray();
        for (int left = 0, right = raw.length - 1; left < right; left++, right--) {
            byte tmp = raw[left];
            raw[left] = raw[right];
            raw[right] = tmp;
        }

        String line = new String(raw, StandardCharsets.UTF_8).trim();
        if (line.isEmpty() || line.equals(HEADER)) {
            return Optional.empty();
        }

        String[] parts = line.split(",");
        if (parts.length != 2) {
            return Optional.empty();
        }

        try {
            BigDecimal price = new BigDecimal(parts[1].trim());
            if (price.signum() > 0) {
                return Optional.of(price);
            }
        } catch (NumberFormatException ignored) {
            // Skip malformed records.
        }

        return Optional.empty();
    }
}
