package ru.mediaportal.cms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.entity.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}
