package ru.mediaportal.cms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
