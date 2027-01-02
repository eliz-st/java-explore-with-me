package ru.practicum.stats.client;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class StatsClientTest {

    @Test
    void shouldSendHit() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(restTemplate).build();

        StatsClient client = new StatsClient(
                "http://localhost:9090", restTemplate);

        EndpointHitDto dto = new EndpointHitDto(
                "ewm-main-service",
                "/events/1",
                "192.168.1.10",
                LocalDateTime.of(2027, 1, 1, 17, 0)
        );

        String requestBody = "{\"app\":\"ewm-main-service\","
                + "\"uri\":\"/events/1\","
                + "\"ip\":\"192.168.1.10\","
                + "\"timestamp\":\"2027-01-01 17:00:00\"}";

        server.expect(requestTo("http://localhost:9090/hit"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(requestBody))
                .andRespond(withStatus(HttpStatus.CREATED));

        client.saveHit(dto);

        server.verify();
    }

    @Test
    void shouldGetStats() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(restTemplate).build();

        StatsClient client = new StatsClient(
                "http://localhost:9090", restTemplate);

        String responseBody = "[{\"app\":\"ewm-main-service\","
                + "\"uri\":\"/events/1\","
                + "\"hits\":1}]";

        server.expect(requestTo(
                        "http://localhost:9090/stats"
                                + "?start=2027-01-01%2000:00:00"
                                + "&end=2027-01-02%2000:00:00"
                                + "&unique=true"
                                + "&uris=/events/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        List<ViewStatsDto> result = client.getStats(
                LocalDateTime.of(2027, 1, 1, 0, 0),
                LocalDateTime.of(2027, 1, 2, 0, 0),
                List.of("/events/1"),
                true
        );

        assertEquals(1, result.size());
        assertEquals("ewm-main-service", result.getFirst().getApp());
        assertEquals("/events/1", result.getFirst().getUri());
        assertEquals(1L, result.getFirst().getHits());

        server.verify();
    }

    @Test
    void shouldReadServerUrlFromProperties() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(StatsClientConfig.class)) {

            String expectedUrl = context.getEnvironment()
                    .getRequiredProperty("stats-server.url");

            StatsClient client = context.getBean(StatsClient.class);

            assertEquals(
                    expectedUrl,
                    ReflectionTestUtils.getField(client, "serverUrl")
            );
        }
    }
}