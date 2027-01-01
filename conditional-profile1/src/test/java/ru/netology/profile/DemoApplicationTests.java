package ru.netology.profile;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class DemoApplicationTests {

    private static final int DEV_PORT = 8080;
    private static final int PROD_PORT = 8081;

    private static final GenericContainer<?> devApp = new GenericContainer<>("devapp")
            .withExposedPorts(DEV_PORT)
            .waitingFor(Wait.forHttp("/profile"));

    private static final GenericContainer<?> prodApp = new GenericContainer<>("prodapp")
            .withExposedPorts(PROD_PORT)
            .waitingFor(Wait.forHttp("/profile"));

    @Autowired
    TestRestTemplate restTemplate;

    @BeforeAll
    static void setUp() {
        devApp.start();
        prodApp.start();
    }

    @AfterAll
    static void tearDown() {
        devApp.stop();
        prodApp.stop();
    }

    @Test
    void devProfileTest() {
        assertEquals("Current profile is dev", requestProfile(devApp, DEV_PORT));
    }

    @Test
    void prodProfileTest() {
        assertEquals("Current profile is production", requestProfile(prodApp, PROD_PORT));
    }

    private String requestProfile(GenericContainer<?> app, int port) {
        String url = "http://" + app.getHost() + ":" + app.getMappedPort(port) + "/profile";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        return response.getBody();
    }
}
