package ru.mediaportal.cms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.entity.Content;

public interface ContentRepository extends JpaRepository<Content, Long> {
}
