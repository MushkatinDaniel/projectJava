package com.example.memorydemo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(name = "app.autoload.enabled", havingValue = "true")
public class MemoryLoadScheduler {

    private static final Logger log = LoggerFactory.getLogger(MemoryLoadScheduler.class);

    private static final int STEP_MB = 20;
    private static final int TARGET_MB = 400;
    private static final int HOLD_TICKS = 36;   // 36 * 5 с = 3 минуты
    private static final int PAUSE_TICKS = 24;  // 24 * 5 с = 2 минуты

    private final MemoryHolder holder;
    private int holdTicks;
    private int pauseTicks;

    public MemoryLoadScheduler(MemoryHolder holder) {
        this.holder = holder;
    }

    @Scheduled(initialDelay = 30_000, fixedRate = 5_000)
    public void tick() {
        int target = Math.min(TARGET_MB, holder.limitMb());

        if (pauseTicks > 0) {
            pauseTicks--;
        } else if (holder.retainedMb() < target) {
            holder.allocate(Math.min(STEP_MB, target - holder.retainedMb()));
            log.info("Удерживается {} МБ", holder.retainedMb());
        } else if (++holdTicks >= HOLD_TICKS) {
            holder.clear();
            holdTicks = 0;
            pauseTicks = PAUSE_TICKS;
            log.info("Память освобождена");
        }
    }
}
