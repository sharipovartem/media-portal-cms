package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.PageResponse;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.service.PopularityService;
import ru.mediaportal.cms.service.PodcastService;

@RestController
@RequestMapping("/api/podcasts")
@Tag(name = "Подкасты")
public class PodcastController {

    private final PodcastService service;
    private final PopularityService popularity;

    public PodcastController(PodcastService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать подкаст с эпизодами")
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastRequest request) {
        PodcastResponse created = service.create(request);
        return ResponseEntity.created(Locations.of(created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Получить список подкастов")
    public PageResponse<PodcastResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст с эпизодами по id (учитывается как просмотр)")
    public PodcastResponse get(@PathVariable Long id) {
        PodcastResponse response = service.get(id);
        popularity.recordView(id);
        return response;
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст с эпизодами")
    public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить подкаст с эпизодами")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
