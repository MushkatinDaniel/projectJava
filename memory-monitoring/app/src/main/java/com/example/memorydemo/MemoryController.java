package com.example.memorydemo;

import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/memory")
public class MemoryController {

    private final MemoryHolder holder;

    public MemoryController(MemoryHolder holder) {
        this.holder = holder;
    }

    @GetMapping
    public Map<String, Integer> status() {
        return Map.of("retainedMb", holder.retainedMb(), "limitMb", holder.limitMb());
    }

    @PostMapping("/allocate")
    public Map<String, Integer> allocate(@RequestParam(name = "mb", defaultValue = "100") int mb) {
        int added = holder.allocate(mb);
        return Map.of("addedMb", added, "retainedMb", holder.retainedMb());
    }

    @DeleteMapping
    public Map<String, Integer> clear() {
        holder.clear();
        return status();
    }
}
