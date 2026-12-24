package ru.mediaportal.cms.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.EpisodeRequest;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.entity.ContentType;
import ru.mediaportal.cms.entity.Podcast;
import ru.mediaportal.cms.entity.PodcastEpisode;
import ru.mediaportal.cms.repository.PodcastRepository;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PodcastService extends AbstractContentService<Podcast, PodcastRequest, PodcastResponse> {

    public PodcastService(PodcastRepository repository, ApplicationEventPublisher events) {
        super(repository, events);
    }

    @Override
    public ContentType type() {
        return ContentType.PODCAST;
    }

    @Override
    protected Podcast toEntity(PodcastRequest request) {
        Podcast podcast = new Podcast(request.title());
        request.episodes().forEach(episode -> podcast.addEpisode(newEpisode(episode)));
        return podcast;
    }

    /**
     * Эпизоды сопоставляются по номеру: совпавшие обновляются на месте, отсутствующие в запросе удаляются,
     * новые добавляются. Так не нарушается уникальность номера при пересохранении списка.
     */
    @Override
    protected void apply(Podcast podcast, PodcastRequest request) {
        podcast.setTitle(request.title());

        Set<Integer> requested = request.episodes().stream()
                .map(EpisodeRequest::number)
                .collect(Collectors.toSet());
        podcast.retainEpisodesWithNumbers(requested);

        request.episodes().forEach(episode -> podcast.findEpisodeByNumber(episode.number())
                .ifPresentOrElse(
                        existing -> existing.update(episode.number(), episode.title(),
                                episode.audioUrl(), episode.durationSeconds()),
                        () -> podcast.addEpisode(newEpisode(episode))));
    }

    @Override
    protected PodcastResponse toResponse(Podcast podcast) {
        return PodcastResponse.from(podcast);
    }

    private static PodcastEpisode newEpisode(EpisodeRequest request) {
        return new PodcastEpisode(request.number(), request.title(), request.audioUrl(), request.durationSeconds());
    }
}
