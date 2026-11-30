package id.my.hendisantika.logstash.controller;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Created by IntelliJ IDEA.
 * Project : spring-boot-logstash
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 30/11/26
 * Time: 15.46
 */

/**
 * REST Controller for testing log integration with Elastic Cloud Logstash
 */
@Slf4j
@RestController
@RequestMapping("/api/logs")
public class LogTestController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> logInfo(@RequestParam(defaultValue = "Test") String message) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        log.info("INFO log test: {}", message);

        Map<String, Object> response = new HashMap<>();
        response.put("level", "INFO");
        response.put("message", message);
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/debug")
    public ResponseEntity<Map<String, Object>> logDebug(@RequestParam(defaultValue = "Debug test") String message) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        log.debug("DEBUG log test: {}", message);

        Map<String, Object> response = new HashMap<>();
        response.put("level", "DEBUG");
        response.put("message", message);
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/warn")
    public ResponseEntity<Map<String, Object>> logWarn(@RequestParam(defaultValue = "Warning test") String message) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        log.warn("WARN log test: {}", message);

        Map<String, Object> response = new HashMap<>();
        response.put("level", "WARN");
        response.put("message", message);
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/error")
    public ResponseEntity<Map<String, Object>> logError(@RequestParam(defaultValue = "Error test") String message) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        log.error("ERROR log test: {}", message);

        Map<String, Object> response = new HashMap<>();
        response.put("level", "ERROR");
        response.put("message", message);
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exception")
    public ResponseEntity<Map<String, Object>> logException() {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        try {
            throw new RuntimeException("Simulated exception for testing");
        } catch (Exception e) {
            log.error("Exception occurred during test", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("level", "ERROR");
        response.put("message", "Exception logged with stack trace");
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> logWithUserId(@PathVariable String userId,
                                                               @RequestParam(defaultValue = "User action") String action) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        MDC.put("userId", userId);

        log.info("User action logged - UserId: {}, Action: {}", userId, action);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("action", action);
        response.put("traceId", traceId);
        response.put("timestamp", LocalDateTime.now());

        MDC.clear();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        log.debug("Health check called");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}
