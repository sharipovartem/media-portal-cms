package ru.mediaportal.cms.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.cms.dto.PageResponse;
import ru.mediaportal.cms.entity.Content;
import ru.mediaportal.cms.entity.ContentType;
import ru.mediaportal.cms.event.ContentDeletedEvent;
import ru.mediaportal.cms.exception.ContentNotFoundException;

/**
 * Общий CRUD для всех типов контента. Наследники описывают только преобразования между DTO и сущностью.
 *
 * @param <E> сущность
 * @param <Q> входной DTO
 * @param <R> выходной DTO
 */
public abstract class AbstractContentService<E extends Content, Q, R> {

    private static final String CACHE_RESOLVER = "contentCacheResolver";

    private final JpaRepository<E, Long> repository;
    private final ApplicationEventPublisher events;

    protected AbstractContentService(JpaRepository<E, Long> repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    public abstract ContentType type();

    protected abstract E toEntity(Q request);

    protected abstract void apply(E entity, Q request);

    protected abstract R toResponse(E entity);

    @Transactional
    public R create(Q request) {
        return toResponse(repository.save(toEntity(request)));
    }

    @Cacheable(cacheResolver = CACHE_RESOLVER, key = "#id")
    @Transactional(readOnly = true)
    public R get(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<R> list(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        return PageResponse.from(repository.findAll(pageable), this::toResponse);
    }

    @CacheEvict(cacheResolver = CACHE_RESOLVER, key = "#id")
    @Transactional
    public R update(Long id, Q request) {
        E entity = find(id);
        apply(entity, request);
        return toResponse(entity);
    }

    @CacheEvict(cacheResolver = CACHE_RESOLVER, key = "#id")
    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
        events.publishEvent(new ContentDeletedEvent(id));
    }

    private E find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException(type(), id));
    }
}
