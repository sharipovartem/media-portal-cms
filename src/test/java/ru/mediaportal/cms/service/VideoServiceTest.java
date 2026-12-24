package ru.mediaportal.cms.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ru.mediaportal.cms.dto.VideoRequest;
import ru.mediaportal.cms.entity.Video;
import ru.mediaportal.cms.exception.ContentNotFoundException;
import ru.mediaportal.cms.repository.VideoRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository repository;
    @Mock
    private ApplicationEventPublisher events;
    @InjectMocks
    private VideoService service;

    @Test
    void updateChangesVideo() {
        Video video = new Video("Старое", "https://example.com/old.mp4", 10);
        when(repository.findById(1L)).thenReturn(Optional.of(video));

        var response = service.update(1L, new VideoRequest("Новое", "https://example.com/new.mp4", 20));

        assertThat(response.title()).isEqualTo("Новое");
        assertThat(response.url()).isEqualTo("https://example.com/new.mp4");
        assertThat(response.durationSeconds()).isEqualTo(20);
    }

    @Test
    void updateOfMissingVideoFails() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(7L, new VideoRequest("x", "https://example.com/x", 1)))
                .isInstanceOf(ContentNotFoundException.class);
    }
}
