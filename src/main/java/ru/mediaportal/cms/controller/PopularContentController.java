package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.PopularContentResponse;
import ru.mediaportal.cms.service.PopularityService;

import java.util.List;

@RestController
@RequestMapping("/api/popular")
@Tag(name = "Популярное")
public class PopularContentController {

    private final PopularityService popularity;

    public PopularContentController(PopularityService popularity) {
        this.popularity = popularity;
    }

    @GetMapping
    @Operation(summary = "Самые просматриваемые материалы за последний час")
    public List<PopularContentResponse> top(@RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        return popularity.top(limit);
    }
}
