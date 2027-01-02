package ru.practicum.stats.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:stats-client.properties")
public class StatsClientConfig {

    @Bean
    public StatsClient statsClient(@Value("${stats-server.url}") String serverUrl) {
        return new StatsClient(serverUrl);
    }
}
