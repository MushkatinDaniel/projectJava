package com.example.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record TaskRequest(
        @NotBlank(message = "Название не должно быть пустым")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String title,

        @Size(max = 500, message = "Описание не длиннее 500 символов")
        String description,

        Boolean completed) {
}
