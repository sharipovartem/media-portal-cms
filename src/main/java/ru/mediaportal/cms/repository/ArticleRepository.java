package ru.mediaportal.cms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {
}
