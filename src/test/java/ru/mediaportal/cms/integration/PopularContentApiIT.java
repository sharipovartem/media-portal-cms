package ru.mediaportal.cms.integration;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PopularContentApiIT extends AbstractIntegrationTest {

    @Test
    void ratingIsOrderedByViewsAndForgetsDeletedContent() throws Exception {
        long rare = create("/api/videos",
                "{\"title\":\"Редкое\",\"url\":\"https://example.com/a\",\"durationSeconds\":1}");
        long hit = create("/api/videos",
                "{\"title\":\"Хит\",\"url\":\"https://example.com/b\",\"durationSeconds\":1}");

        mvc.perform(get("/api/videos/{id}", rare)).andExpect(status().isOk());
        for (int i = 0; i < 3; i++) {
            // Просмотры из кеша тоже должны учитываться
            mvc.perform(get("/api/videos/{id}", hit)).andExpect(status().isOk());
        }

        mvc.perform(get("/api/popular"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(hit))
                .andExpect(jsonPath("$[0].type").value("VIDEO"))
                .andExpect(jsonPath("$[0].views").value(3))
                .andExpect(jsonPath("$[1].id").value(rare));
        mvc.perform(get("/api/popular").param("limit", "1"))
                .andExpect(jsonPath("$.length()").value(1));

        mvc.perform(delete("/api/videos/{id}", hit)).andExpect(status().isNoContent());

        mvc.perform(get("/api/popular"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(rare));
    }

    @Test
    void invalidLimitIsRejected() throws Exception {
        mvc.perform(get("/api/popular").param("limit", "0")).andExpect(status().isBadRequest());
    }
}
