package com.example.memorydemo;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {


    private final Counter okCalls;
    private final Counter notFoundCalls;
    private final Counter errorCalls;
    private final Counter customCalls;

    public ApiController(MeterRegistry registry) {
        this.okCalls = callCounter(registry, "ok");
        this.notFoundCalls = callCounter(registry, "not-found");
        this.errorCalls = callCounter(registry, "error");
        this.customCalls = callCounter(registry, "custom");
    }


    private static Counter callCounter(MeterRegistry registry, String method) {
        return Counter.builder("app.controller.calls")
                .description("Количество вызовов методов контроллера")
                .tag("method", method)
                .register(registry);
    }

    @GetMapping("/ok")
    public ResponseEntity<String> ok() {
        okCalls.increment();
        return ResponseEntity.ok("OK");
    }

    @GetMapping("/not-found")
    public ResponseEntity<String> notFound() {
        notFoundCalls.increment();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not Found");
    }

    @GetMapping("/error")
    public ResponseEntity<String> error() {
        errorCalls.increment();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error");
    }


    @GetMapping("/custom")
    public Map<String, Double> custom() {
        customCalls.increment();
        return Map.of(
                "ok", okCalls.count(),
                "notFound", notFoundCalls.count(),
                "error", errorCalls.count(),
                "custom", customCalls.count());
    }
}
