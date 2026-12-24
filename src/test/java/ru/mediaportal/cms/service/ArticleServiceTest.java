package ru.mediaportal.cms.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.entity.Article;
import ru.mediaportal.cms.event.ContentDeletedEvent;
import ru.mediaportal.cms.exception.ContentNotFoundException;
import ru.mediaportal.cms.repository.ArticleRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final Instant PUBLISHED = Instant.parse("2026-01-15T10:00:00Z");

    @Mock
    private ArticleRepository repository;
    @Mock
    private ApplicationEventPublisher events;

    private ArticleService service;

    @BeforeEach
    void setUp() {
        service = new ArticleService(repository, events);
    }

    @Test
    void createSavesEntityBuiltFromRequest() {
        when(repository.save(any(Article.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArticleResponse response = service.create(new ArticleRequest("Заголовок", "Текст", "Автор", PUBLISHED));

        assertThat(response.title()).isEqualTo("Заголовок");
        assertThat(response.text()).isEqualTo("Текст");
        assertThat(response.author()).isEqualTo("Автор");
        assertThat(response.publishedAt()).isEqualTo(PUBLISHED);
    }

    @Test
    void getReturnsExistingArticle() {
        when(repository.findById(1L)).thenReturn(Optional.of(article()));

        assertThat(service.get(1L).title()).isEqualTo("Старый заголовок");
    }

    @Test
    void getThrowsWhenArticleIsMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ContentNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void listRequestsSortedPage() {
        PageRequest pageable = PageRequest.of(1, 5, Sort.by("id"));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(article()), pageable, 6));

        var page = service.list(1, 5);

        assertThat(page.items()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(6);
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @Test
    void updateChangesAllFields() {
        Article article = article();
        when(repository.findById(1L)).thenReturn(Optional.of(article));

        service.update(1L, new ArticleRequest("Новый", "Новый текст", "Редактор", PUBLISHED.plusSeconds(60)));

        assertThat(article.getTitle()).isEqualTo("Новый");
        assertThat(article.getText()).isEqualTo("Новый текст");
        assertThat(article.getAuthor()).isEqualTo("Редактор");
        assertThat(article.getPublishedAt()).isEqualTo(PUBLISHED.plusSeconds(60));
    }

    @Test
    void deleteRemovesArticleAndPublishesEvent() {
        Article article = article();
        when(repository.findById(1L)).thenReturn(Optional.of(article));

        service.delete(1L);

        verify(repository).delete(article);
        verify(events).publishEvent(new ContentDeletedEvent(1L));
    }

    @Test
    void deleteOfMissingArticleChangesNothing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(42L)).isInstanceOf(ContentNotFoundException.class);
        verify(repository, never()).delete(any());
        verifyNoInteractions(events);
    }

    private static Article article() {
        return new Article("Старый заголовок", "Старый текст", "Автор", PUBLISHED);
    }
}
