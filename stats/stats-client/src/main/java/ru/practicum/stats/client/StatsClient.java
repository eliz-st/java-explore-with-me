package ru.practicum.stats.client;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class StatsClient {

    private final RestTemplate restTemplate;
    private final String serverUrl;

    public StatsClient(String serverUrl) {
        this(serverUrl, new RestTemplate());
    }

    public StatsClient(String serverUrl, RestTemplate restTemplate) {
        this.serverUrl = serverUrl;
        this.restTemplate = restTemplate;

    }

    public void saveHit(EndpointHitDto dto) {
        restTemplate.postForEntity(serverUrl + "/hit", dto, Void.class);
    }

    public List<ViewStatsDto> getStats(
            LocalDateTime start, LocalDateTime end,
            List<String> uris, boolean unique) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String startText = start.format(formatter);
        String endText = end.format(formatter);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(serverUrl + "/stats");
        builder.queryParam("start", startText);
        builder.queryParam("end", endText);
        builder.queryParam("unique", unique);

        if (uris != null && !uris.isEmpty()) {
            builder.queryParam("uris", uris.toArray());
        }

        URI requestUri = builder.build().encode().toUri();

        ViewStatsDto[] response = restTemplate.getForObject(requestUri, ViewStatsDto[].class);

        if (response == null) {
            return List.of();
        }

        return Arrays.asList(response);
    }
}
