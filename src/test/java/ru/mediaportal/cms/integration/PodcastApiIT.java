package ru.mediaportal.cms.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PodcastApiIT extends AbstractIntegrationTest {

    @Test
    void episodesAreCreatedReplacedAndDeletedWithPodcast() throws Exception {
        long id = create("/api/podcasts", podcast(episode(2, "Второй"), episode(1, "Первый")));

        mvc.perform(get("/api/podcasts/{id}", id))
                .andExpect(jsonPath("$.episodes[0].number").value(1))
                .andExpect(jsonPath("$.episodes[1].number").value(2));

        mvc.perform(put("/api/podcasts/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(podcast(episode(2, "Второй, исправленный"), episode(3, "Третий"))))
                .andExpect(status().isOk());

        mvc.perform(get("/api/podcasts/{id}", id))
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].title").value("Второй, исправленный"))
                .andExpect(jsonPath("$.episodes[1].number").value(3));
        assertThat(episodeCount()).isEqualTo(2);

        mvc.perform(get("/api/podcasts"))
                .andExpect(jsonPath("$.items[0].episodes.length()").value(2));

        mvc.perform(delete("/api/podcasts/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/podcasts/{id}", id)).andExpect(status().isNotFound());
        assertThat(episodeCount()).isZero();
    }

    @Test
    void duplicateEpisodeNumbersAreRejected() throws Exception {
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON)
                        .content(podcast(episode(1, "a"), episode(1, "b"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("episodes"));
    }

    @Test
    void invalidEpisodeIsReportedWithItsPosition() throws Exception {
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON)
                        .content(podcast(episode(1, ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("episodes[0].title"));
    }

    private Integer episodeCount() {
        return jdbc.queryForObject("SELECT count(*) FROM podcast_episode", Integer.class);
    }

    private static String podcast(String... episodes) {
        return "{\"title\":\"Подкаст\",\"episodes\":[" + String.join(",", episodes) + "]}";
    }

    private static String episode(int number, String title) {
        return "{\"number\":%d,\"title\":\"%s\",\"audioUrl\":\"https://example.com/%d.mp3\",\"durationSeconds\":60}"
                .formatted(number, title, number);
    }
}
