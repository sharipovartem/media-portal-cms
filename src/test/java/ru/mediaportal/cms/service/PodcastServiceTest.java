package ru.mediaportal.cms.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ru.mediaportal.cms.dto.EpisodeRequest;
import ru.mediaportal.cms.dto.EpisodeResponse;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.entity.Podcast;
import ru.mediaportal.cms.entity.PodcastEpisode;
import ru.mediaportal.cms.repository.PodcastRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository repository;
    @Mock
    private ApplicationEventPublisher events;
    @InjectMocks
    private PodcastService service;

    @Test
    void createLinksEpisodesToPodcastAndSortsThem() {
        when(repository.save(any(Podcast.class))).thenAnswer(invocation -> {
            Podcast saved = invocation.getArgument(0);
            assertThat(saved.getEpisodes()).allSatisfy(e -> assertThat(e.getPodcast()).isSameAs(saved));
            return saved;
        });

        PodcastResponse response = service.create(new PodcastRequest("Подкаст", List.of(episode(2), episode(1))));

        assertThat(response.episodes()).extracting(EpisodeResponse::number).containsExactly(1, 2);
    }

    @Test
    void updateMergesEpisodesByNumber() {
        Podcast podcast = new Podcast("Подкаст");
        PodcastEpisode kept = new PodcastEpisode(1, "Первый", "https://example.com/1.mp3", 100);
        podcast.addEpisode(kept);
        podcast.addEpisode(new PodcastEpisode(2, "Второй", "https://example.com/2.mp3", 100));
        when(repository.findById(1L)).thenReturn(Optional.of(podcast));

        PodcastResponse response = service.update(1L,
                new PodcastRequest("Новое имя", List.of(episode(1), episode(3))));

        assertThat(response.title()).isEqualTo("Новое имя");
        assertThat(response.episodes()).extracting(EpisodeResponse::number).containsExactly(1, 3);
        // Совпавший эпизод обновлён на месте, а не пересоздан
        assertThat(podcast.findEpisodeByNumber(1)).containsSame(kept);
        assertThat(kept.getTitle()).isEqualTo("Эпизод 1");
    }

    private static EpisodeRequest episode(int number) {
        return new EpisodeRequest(number, "Эпизод " + number, "https://example.com/" + number + ".mp3", 60);
    }
}
