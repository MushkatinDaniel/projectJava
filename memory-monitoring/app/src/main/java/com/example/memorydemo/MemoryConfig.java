package com.example.memorydemo;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {


    @Bean
    MemoryHolder memoryHolder() {
        return new MemoryHolder(Runtime.getRuntime().maxMemory(), 0.80);
    }


    @Bean
    MeterBinder retainedMemoryMetric(MemoryHolder holder) {
        return registry -> Gauge.builder("app.memory.retained", holder, MemoryHolder::retainedBytes)
                .description("Память, удерживаемая алгоритмом нагрузки")
                .baseUnit("bytes")
                .register(registry);
    }
}
