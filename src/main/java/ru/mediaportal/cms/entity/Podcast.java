package ru.mediaportal.cms.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "podcast")
@DiscriminatorValue("PODCAST")
public class Podcast extends Content {

    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<PodcastEpisode> episodes = new ArrayList<>();

    protected Podcast() {
    }

    public Podcast(String title) {
        super(title);
    }

    @Override
    public ContentType getType() {
        return ContentType.PODCAST;
    }

    public List<PodcastEpisode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }

    public Optional<PodcastEpisode> findEpisodeByNumber(int number) {
        return episodes.stream().filter(episode -> episode.getNumber() == number).findFirst();
    }

    /** Добавляет эпизод и поддерживает обе стороны связи. */
    public void addEpisode(PodcastEpisode episode) {
        episodes.add(episode);
        episode.setPodcast(this);
    }

    public void removeEpisode(PodcastEpisode episode) {
        episodes.remove(episode);
    }

    public void retainEpisodesWithNumbers(Set<Integer> numbers) {
        episodes.removeIf(episode -> !numbers.contains(episode.getNumber()));
    }
}
