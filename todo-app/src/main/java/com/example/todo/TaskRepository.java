package com.example.todo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;


@Repository
public class TaskRepository {

    private final ConcurrentSkipListMap<Long, Task> tasks = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Task create(String title, String description, boolean completed) {
        long id = sequence.incrementAndGet();
        Task task = new Task(id, title, description, completed);
        tasks.put(id, task);
        return task;
    }

    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }


    public Optional<Task> update(long id, String title, String description, boolean completed) {
        return Optional.ofNullable(tasks.computeIfPresent(id,
                (key, old) -> new Task(key, title, description, completed)));
    }

    public boolean delete(long id) {
        return tasks.remove(id) != null;
    }

    public void clear() {
        tasks.clear();
    }
}
