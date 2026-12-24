package ru.mediaportal.cms.dto;

import ru.mediaportal.cms.entity.PodcastEpisode;

public record EpisodeResponse(int number, String title, String audioUrl, int durationSeconds) {

    public static EpisodeResponse from(PodcastEpisode episode) {
        return new EpisodeResponse(episode.getNumber(), episode.getTitle(), episode.getAudioUrl(),
                episode.getDurationSeconds());
    }
}
