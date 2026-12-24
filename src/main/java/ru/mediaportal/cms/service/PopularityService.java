package ru.mediaportal.cms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.zset.Aggregate;
import org.springframework.data.redis.connection.zset.Weights;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.mediaportal.cms.dto.PopularContentResponse;
import ru.mediaportal.cms.entity.Content;
import ru.mediaportal.cms.event.ContentDeletedEvent;
import ru.mediaportal.cms.exception.PopularityUnavailableException;
import ru.mediaportal.cms.repository.ContentRepository;

import java.time.Clock;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * Рейтинг популярного за скользящий час. Просмотры каждой минуты копятся в отдельном Sorted Set,
 * рейтинг получается объединением (ZUNION) последних 60 множеств. Старые множества удаляются по TTL.
 */
@Service
public class PopularityService {

    static final int WINDOW_MINUTES = 60;
    private static final String KEY_PREFIX = "popular:views:";
    private static final Duration BUCKET_TTL = Duration.ofMinutes(WINDOW_MINUTES + 1);
    private static final Logger log = LoggerFactory.getLogger(PopularityService.class);

    private final StringRedisTemplate redis;
    private final ContentRepository contentRepository;
    private final Clock clock;

    public PopularityService(StringRedisTemplate redis, ContentRepository contentRepository, Clock clock) {
        this.redis = redis;
        this.contentRepository = contentRepository;
        this.clock = clock;
    }

    /** Статистика вторична: если Redis недоступен, материал всё равно должен отдаваться. */
    public void recordView(Long contentId) {
        String key = key(currentMinute());
        try {
            redis.opsForZSet().incrementScore(key, contentId.toString(), 1);
            redis.expire(key, BUCKET_TTL);
        } catch (DataAccessException e) {
            log.warn("Не удалось учесть просмотр материала {}: {}", contentId, e.getMessage());
        }
    }

    public List<PopularContentResponse> top(int limit) {
        Set<TypedTuple<String>> union = viewsInWindow();
        if (union == null || union.isEmpty()) {
            return List.of();
        }

        List<TypedTuple<String>> ranked = union.stream()
                .sorted(Comparator.<TypedTuple<String>>comparingDouble(TypedTuple::getScore).reversed()
                        .thenComparing(tuple -> Long.parseLong(tuple.getValue())))
                .limit(limit)
                .toList();

        Map<Long, Content> content = contentRepository
                .findAllById(ranked.stream().map(tuple -> Long.valueOf(tuple.getValue())).toList())
                .stream()
                .collect(Collectors.toMap(Content::getId, Function.identity()));

        return ranked.stream()
                .map(tuple -> toResponse(content.get(Long.valueOf(tuple.getValue())), tuple.getScore()))
                .filter(Objects::nonNull)
                .toList();
    }

    private Set<TypedTuple<String>> viewsInWindow() {
        List<String> keys = windowKeys();
        try {
            return redis.opsForZSet().unionWithScores(
                    keys.get(0), keys.subList(1, keys.size()), Aggregate.SUM, Weights.fromSetCount(keys.size()));
        } catch (DataAccessException e) {
            throw new PopularityUnavailableException(e);
        }
    }

    @TransactionalEventListener
    public void onContentDeleted(ContentDeletedEvent event) {
        try {
            String member = event.contentId().toString();
            windowKeys().forEach(key -> redis.opsForZSet().remove(key, member));
        } catch (DataAccessException e) {
            log.warn("Не удалось убрать материал {} из рейтинга: {}", event.contentId(), e.getMessage());
        }
    }

    private static PopularContentResponse toResponse(Content content, Double views) {
        return content == null ? null
                : new PopularContentResponse(content.getId(), content.getType(), content.getTitle(), views.longValue());
    }

    private List<String> windowKeys() {
        long now = currentMinute();
        return LongStream.range(0, WINDOW_MINUTES).mapToObj(offset -> key(now - offset)).toList();
    }

    private long currentMinute() {
        return clock.instant().getEpochSecond() / 60;
    }

    private static String key(long minute) {
        return KEY_PREFIX + minute;
    }
}
