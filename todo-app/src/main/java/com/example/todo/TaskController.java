package com.example.todo;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody TaskRequest request) {
        return repository.create(request.title(), request.description(),
                Boolean.TRUE.equals(request.completed()));
    }

    @GetMapping
    public List<Task> findAll() {
        return repository.findAll();
    }


    @PutMapping("/{id}")
    public Task update(@PathVariable("id") long id, @Valid @RequestBody TaskRequest request) {
        return repository.update(id, request.title(), request.description(),
                        Boolean.TRUE.equals(request.completed()))
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        if (!repository.delete(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
