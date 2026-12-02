package com.springbootai.service;

import com.springbootai.bean.LogEntry;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class LocalLogService {
    private static final long MAX_LOG_SIZE = 1024 * 1024;
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path logFile = Paths.get(
            System.getProperty("user.dir"),
            "logs",
            "hr-system.log"
    );

    public synchronized void info(String event, String message) {
        write("INFO", event, message);
    }

    public synchronized void warn(String event, String message) {
        write("WARN", event, message);
    }

    public synchronized void error(String event, String message) {
        write("ERROR", event, message);
    }

    public List<LogEntry> recentLoginLogs(int requestedLimit) {
        int limit = Math.min(Math.max(requestedLimit, 1), 20);
        if (!Files.exists(logFile)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            List<LogEntry> entries = new ArrayList<>();
            for (int index = lines.size() - 1; index >= 0 && entries.size() < limit; index--) {
                String line = lines.get(index);
                String[] parts = line.split("\\s*\\|\\s*", 4);
                if (parts.length == 4 && parts[2].startsWith("LOGIN_")) {
                    entries.add(new LogEntry(parts[0], parts[1], parts[2], parts[3]));
                }
            }
            return entries;
        } catch (IOException exception) {
            return List.of();
        }
    }

    private void write(String level, String event, String message) {
        try {
            Files.createDirectories(logFile.getParent());
            rotateIfNeeded();
            String line = "%s | %s | %s | %s%n".formatted(
                    LocalDateTime.now().format(TIME_FORMATTER),
                    level,
                    safe(event),
                    safe(message)
            );
            Files.writeString(
                    logFile,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ignored) {
            // 日志写入失败不应阻断主业务。
        }
    }

    private void rotateIfNeeded() throws IOException {
        if (Files.exists(logFile) && Files.size(logFile) > MAX_LOG_SIZE) {
            Files.move(
                    logFile,
                    logFile.resolveSibling("hr-system.log.1"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private String safe(String value) {
        return value == null
                ? ""
                : value.replace("\r", " ").replace("\n", " ").replace("|", "/");
    }
}
