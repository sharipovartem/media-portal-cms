package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ArticleRequest(
        @Schema(example = "Как устроен медиапортал")
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "Полный текст статьи")
        @NotBlank @Size(max = 100_000) String text,
        @Schema(example = "Анна Иванова")
        @NotBlank @Size(max = 255) String author,
        @Schema(example = "2026-01-15T10:00:00Z")
        @NotNull Instant publishedAt) {
}
