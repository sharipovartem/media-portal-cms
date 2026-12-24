package ru.mediaportal.cms.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.VideoRequest;
import ru.mediaportal.cms.dto.VideoResponse;
import ru.mediaportal.cms.entity.ContentType;
import ru.mediaportal.cms.entity.Video;
import ru.mediaportal.cms.repository.VideoRepository;

@Service
public class VideoService extends AbstractContentService<Video, VideoRequest, VideoResponse> {

    public VideoService(VideoRepository repository, ApplicationEventPublisher events) {
        super(repository, events);
    }

    @Override
    public ContentType type() {
        return ContentType.VIDEO;
    }

    @Override
    protected Video toEntity(VideoRequest request) {
        return new Video(request.title(), request.url(), request.durationSeconds());
    }

    @Override
    protected void apply(Video video, VideoRequest request) {
        video.update(request.title(), request.url(), request.durationSeconds());
    }

    @Override
    protected VideoResponse toResponse(Video video) {
        return VideoResponse.from(video);
    }
}
