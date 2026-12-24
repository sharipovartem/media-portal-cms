package ru.mediaportal.cms.dto;

import ru.mediaportal.cms.entity.Video;

public record VideoResponse(Long id, String title, String url, int durationSeconds) {

    public static VideoResponse from(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
