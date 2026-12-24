package ru.mediaportal.cms.dto;

import ru.mediaportal.cms.entity.Podcast;
import ru.mediaportal.cms.entity.PodcastEpisode;

import java.util.Comparator;
import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeResponse> episodes) {

    public static PodcastResponse from(Podcast podcast) {
        List<EpisodeResponse> episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(PodcastEpisode::getNumber))
                .map(EpisodeResponse::from)
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
