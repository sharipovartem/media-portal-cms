package ru.mediaportal.cms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.AbstractCacheResolver;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.CacheOperationInvocationContext;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.dto.VideoResponse;
import ru.mediaportal.cms.entity.ContentType;
import ru.mediaportal.cms.service.AbstractContentService;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Кеш Redis для материалов. Порядок аспекта кеширования выше транзакционного, поэтому кеш
 * очищается уже после фиксации транзакции, а не до неё.
 */
@Configuration
@EnableCaching(order = Ordered.HIGHEST_PRECEDENCE)
public class CacheConfig implements CachingConfigurer {

    private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);
    private static final Map<ContentType, Class<?>> CACHED_TYPES = Map.of(
            ContentType.ARTICLE, ArticleResponse.class,
            ContentType.VIDEO, VideoResponse.class,
            ContentType.PODCAST, PodcastResponse.class);

    static String cacheName(ContentType type) {
        return "content:" + type.name().toLowerCase();
    }

    @Bean
    RedisCacheManagerBuilderCustomizer contentCaches(ObjectMapper objectMapper, CacheProperties properties) {
        return builder -> CACHED_TYPES.forEach((type, responseClass) -> builder.withCacheConfiguration(
                cacheName(type),
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(properties.getRedis().getTimeToLive())
                        .serializeValuesWith(SerializationPair.fromSerializer(
                                new Jackson2JsonRedisSerializer<>(objectMapper, responseClass)))));
    }

    /** Выбирает кеш по типу контента того сервиса, чей метод вызван. */
    @Bean
    CacheResolver contentCacheResolver(CacheManager cacheManager) {
        return new AbstractCacheResolver(cacheManager) {
            @Override
            protected Collection<String> getCacheNames(CacheOperationInvocationContext<?> context) {
                AbstractContentService<?, ?, ?> service = (AbstractContentService<?, ?, ?>) context.getTarget();
                return List.of(cacheName(service.type()));
            }
        };
    }

    /** Отказ Redis не должен ломать CRUD: ошибка кеша только логируется. */
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                warn("чтение", cache, key, e);
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                warn("запись", cache, key, e);
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                warn("удаление", cache, key, e);
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                warn("очистка", cache, "*", e);
            }

            private void warn(String operation, Cache cache, Object key, RuntimeException e) {
                log.warn("Ошибка кеша ({}) {}::{}: {}", operation, cache.getName(), key, e.getMessage());
            }
        };
    }
}
