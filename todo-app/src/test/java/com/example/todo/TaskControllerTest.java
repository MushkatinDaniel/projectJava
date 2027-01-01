package com.example.todo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class TaskControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TaskRepository repository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.clear();
    }

    private ResultActions create(String json) throws Exception {
        return mvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions update(long id, String json) throws Exception {
        return mvc.perform(put("/tasks/{id}", id)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long existingTask() {
        return repository.create("Купить молоко", "2 литра", false).id();
    }

    @Test
    void createsTask() throws Exception {
        create("{\"title\":\"Купить молоко\",\"description\":\"2 литра\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Купить молоко"))
                .andExpect(jsonPath("$.description").value("2 литра"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void returnsAllTasksInCreationOrder() throws Exception {
        repository.create("Первая", null, false);
        repository.create("Вторая", null, true);

        mvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Первая"))
                .andExpect(jsonPath("$[1].completed").value(true));
    }

    @Test
    void updatesTask() throws Exception {
        long id = existingTask();

        update(id, "{\"title\":\"Купить кефир\",\"completed\":true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Купить кефир"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deletesTask() throws Exception {
        long id = existingTask();

        mvc.perform(delete("/tasks/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/tasks")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        create("{\"title\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void rejectsTooLongFields() throws Exception {
        String json = "{\"title\":\"" + "a".repeat(101)
                + "\",\"description\":\"" + "b".repeat(501) + "\"}";

        create(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void rejectsInvalidUpdate() throws Exception {
        update(existingTask(), "{}").andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        create("{oops").andExpect(status().isBadRequest());
    }

    @Test
    void returns404OnUpdateOfMissingTask() throws Exception {
        update(999, "{\"title\":\"x\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void returns404OnDeleteOfMissingTask() throws Exception {
        mvc.perform(delete("/tasks/{id}", 999)).andExpect(status().isNotFound());
    }

    @Test
    void healthEndpointIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
