package ru.practicum.stats.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;
import ru.practicum.stats.mapper.EndpointHitMapper;
import ru.practicum.stats.model.EndpointHit;
import ru.practicum.stats.repository.EndpointHitRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StatsServiceImpl implements StatsService {

    private final EndpointHitRepository repository;

    public StatsServiceImpl(EndpointHitRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void saveHit(EndpointHitDto dto) {
        EndpointHit hit = EndpointHitMapper.toEntity(dto);
        repository.save(hit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ViewStatsDto> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
        if (start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Начало периода не должно быть позже конца");
        }

        if (uris == null || uris.isEmpty()) {
            if (unique) {
                return repository.findUniqueStats(start, end);
            }
            return repository.findStats(start, end);
        }

        if (unique) {
            return repository.findUniqueStatsByUris(start, end, uris);
        } else {
            return repository.findStatsByUris(start, end, uris);
        }
    }
}
