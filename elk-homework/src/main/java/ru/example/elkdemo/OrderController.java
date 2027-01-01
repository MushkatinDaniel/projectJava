package ru.example.elkdemo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @PostMapping("/orders")
    public Order create(@RequestParam("product") String product,
                        @RequestParam("quantity") int quantity) {
        if (quantity <= 0) {
            log.warn("Заказ отклонён: product={}, quantity={}", product, quantity);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity должно быть больше 0");
        }
        Order order = new Order(sequence.incrementAndGet(), product, quantity);
        orders.put(order.id(), order);


        try (MDC.MDCCloseable ignored = MDC.putCloseable("orderId", String.valueOf(order.id()))) {
            log.info("Заказ создан: product={}, quantity={}", product, quantity);
        }
        return order;
    }

    @GetMapping("/orders/{id}")
    public Order find(@PathVariable("id") long id) {
        Order order = orders.get(id);
        if (order == null) {
            log.warn("Заказ не найден: id={}", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден");
        }
        log.info("Заказ получен: id={}", id);
        return order;
    }

    @GetMapping("/error-demo")
    public String errorDemo() {
        try {
            throw new IllegalStateException("Демонстрационная ошибка");
        } catch (IllegalStateException e) {

            log.error("Ошибка при обработке запроса", e);
            return "Ошибка записана в лог";
        }
    }
}
