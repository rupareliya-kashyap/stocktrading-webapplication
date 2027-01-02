package com.pirimid.interns.stocktrading.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class StockPriceRepository {
    private final Path directory;
    private final Map<Path, Object> locks = new ConcurrentHashMap<>();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    public StockPriceRepository(@Value("${stock.price.directory}") String directory) throws IOException {
        this.directory = Files.createDirectories(Path.of(directory));
    }

    private Path getFilePath(String stockSymbol) {
        String symbol = stockSymbol.trim().toLowerCase(Locale.ROOT);
        if (!symbol.matches("[a-z0-9&-]+")) {
            throw new IllegalArgumentException("Invalid stock symbol");
        }

        return directory.resolve(symbol + "_stock_values.txt");
    }

    public void append(String stockSymbol, BigDecimal price) throws IOException {
        if (price.signum() <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        Path path = getFilePath(stockSymbol);
        synchronized (locks.computeIfAbsent(path, key -> new Object())) {
            try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "rw")) {

                long end = file.length();
                if (end > 0) {
                    file.seek(end - 1);

                    if (file.read() != '\n') {
                        throw new IOException("Incomplete price record: " + path);
                    }
                }

                file.seek(end);
                String timestamp = LocalDateTime.now().format(FORMATTER);
                file.writeBytes(timestamp + " " + price.setScale(2).toPlainString() + "\n");
            }
        }
    }

    public Optional<BigDecimal> readLatestPrice(String stockSymbol) throws IOException {
        Path path = getFilePath(stockSymbol);

        synchronized (locks.computeIfAbsent(path, key -> new Object())) {

            if (Files.notExists(path)) {
                return Optional.empty();
            }

            try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "r")) {
                long end = file.length();

                if (end == 0) {
                    return Optional.empty();
                }

                long start = end - 1;
                file.seek(start);

                if (file.read() != '\n') {
                    throw new IOException("Incomplete price record: " + path);
                }

                while (start > 0) {
                    file.seek(start - 1);
                    if (file.read() == '\n') {
                        break;
                    }
                    start--;
                    if (end - start > 128) {
                        throw new IOException("Invalid price record: " + path);
                    }
                }

                file.seek(start);
                String line = file.readLine();
                if (!line.matches("[0-9-]{10} [0-9:]{8} [0-9]+[.][0-9]{2}")) {
                    throw new IOException("Invalid price record: " + path);
                }

                BigDecimal price = new BigDecimal(line.substring(20));
                if (price.signum() <= 0) {
                    throw new IOException("Invalid price: " + path);
                }

                return Optional.of(price);
            }
        }
    }
}