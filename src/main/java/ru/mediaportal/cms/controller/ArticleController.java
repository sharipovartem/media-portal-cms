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
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.service.PopularityService;
import ru.mediaportal.cms.service.ArticleService;

@RestController
@RequestMapping("/api/articles")
@Tag(name = "Статьи")
public class ArticleController {

    private final ArticleService service;
    private final PopularityService popularity;

    public ArticleController(ArticleService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать статью")
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse created = service.create(request);
        return ResponseEntity.created(Locations.of(created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Получить список статей")
    public PageResponse<ArticleResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить статью по id (учитывается как просмотр)")
    public ArticleResponse get(@PathVariable Long id) {
        ArticleResponse response = service.get(id);
        popularity.recordView(id);
        return response;
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить статью")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
