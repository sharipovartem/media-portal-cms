package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.mediaportal.cms.validation.HttpUrl;

public record EpisodeRequest(
        @Schema(example = "1")
        @NotNull @Positive Integer number,
        @Schema(example = "Пилотный выпуск")
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "https://cdn.example.com/audio/episode-1.mp3")
        @NotBlank @Size(max = 2048) @HttpUrl String audioUrl,
        @Schema(example = "1800")
        @NotNull @Positive Integer durationSeconds) {
}
