package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.mediaportal.cms.validation.HttpUrl;

public record VideoRequest(
        @Schema(example = "Интервью с редактором")
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "https://cdn.example.com/video/interview.mp4")
        @NotBlank @Size(max = 2048) @HttpUrl String url,
        @Schema(example = "600")
        @NotNull @Positive Integer durationSeconds) {
}
