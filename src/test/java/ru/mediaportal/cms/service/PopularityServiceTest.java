package ru.mediaportal.cms.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import ru.mediaportal.cms.exception.PopularityUnavailableException;
import ru.mediaportal.cms.repository.ContentRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PopularityServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochSecond(600), ZoneOffset.UTC);

    @Mock
    private StringRedisTemplate redis;
    @Mock
    private ZSetOperations<String, String> zSet;
    @Mock
    private ContentRepository contentRepository;

    private PopularityService service;

    @BeforeEach
    void setUp() {
        service = new PopularityService(redis, contentRepository, CLOCK);
        when(redis.opsForZSet()).thenReturn(zSet);
    }

    @Test
    void viewIsCountedInCurrentMinuteBucketWithTtl() {
        service.recordView(5L);

        verify(zSet).incrementScore("popular:views:10", "5", 1);
        verify(redis).expire("popular:views:10", Duration.ofMinutes(61));
    }

    @Test
    void ratingReportsUnavailableRedis() {
        when(zSet.unionWithScores(anyString(), anyCollection(), any(), any()))
                .thenThrow(new RedisSystemException("таймаут", new RuntimeException()));

        assertThatThrownBy(() -> service.top(10)).isInstanceOf(PopularityUnavailableException.class);
    }

    @Test
    void unavailableRedisDoesNotBreakReading() {
        when(zSet.incrementScore("popular:views:10", "5", 1))
                .thenThrow(new RedisConnectionFailureException("нет соединения"));

        assertThatCode(() -> service.recordView(5L)).doesNotThrowAnyException();
    }
}
