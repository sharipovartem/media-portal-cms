package ru.mediaportal.cms.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.entity.Article;
import ru.mediaportal.cms.entity.ContentType;
import ru.mediaportal.cms.repository.ArticleRepository;

@Service
public class ArticleService extends AbstractContentService<Article, ArticleRequest, ArticleResponse> {

    public ArticleService(ArticleRepository repository, ApplicationEventPublisher events) {
        super(repository, events);
    }

    @Override
    public ContentType type() {
        return ContentType.ARTICLE;
    }

    @Override
    protected Article toEntity(ArticleRequest request) {
        return new Article(request.title(), request.text(), request.author(), request.publishedAt());
    }

    @Override
    protected void apply(Article article, ArticleRequest request) {
        article.update(request.title(), request.text(), request.author(), request.publishedAt());
    }

    @Override
    protected ArticleResponse toResponse(Article article) {
        return ArticleResponse.from(article);
    }
}
