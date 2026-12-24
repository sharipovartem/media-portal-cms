package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.mediaportal.cms.validation.UniqueEpisodeNumbers;

import java.util.List;

public record PodcastRequest(
        @Schema(example = "Разговоры о медиа")
        @NotBlank @Size(max = 255) String title,
        @NotNull @Size(max = 1000) @UniqueEpisodeNumbers List<@NotNull @Valid EpisodeRequest> episodes) {
}
