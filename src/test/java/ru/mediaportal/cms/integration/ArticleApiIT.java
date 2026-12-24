package ru.mediaportal.cms.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ArticleApiIT extends AbstractIntegrationTest {

    private static final String ARTICLE = """
            {"title":"Заголовок","text":"Текст","author":"Автор","publishedAt":"2026-01-15T10:00:00Z"}""";

    @Test
    void fullCrudCycleKeepsCacheConsistent() throws Exception {
        long id = create("/api/articles", ARTICLE);

        // Два чтения подряд: второе обслуживается из кеша
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/api/articles/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Заголовок"))
                    .andExpect(jsonPath("$.publishedAt").value("2026-01-15T10:00:00Z"));
        }

        mvc.perform(put("/api/articles/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(ARTICLE.replace("Заголовок", "Новый заголовок")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/articles/{id}", id))
                .andExpect(jsonPath("$.title").value("Новый заголовок"));

        mvc.perform(get("/api/articles"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].id").value(id));

        mvc.perform(delete("/api/articles/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/articles/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void createReturnsLocation() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(ARTICLE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/articles/1")));
    }

    @Test
    void missingArticleGivesUniform404() throws Exception {
        mvc.perform(get("/api/articles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/articles/999"))
                .andExpect(jsonPath("$.message").isNotEmpty());
        mvc.perform(put("/api/articles/999").contentType(MediaType.APPLICATION_JSON).content(ARTICLE))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/articles/999")).andExpect(status().isNotFound());
    }

    @Test
    void invalidFieldsAreListed() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"text\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field",
                        containsInAnyOrder("title", "text", "author", "publishedAt")));
    }

    @Test
    void malformedRequestsUseSameErrorFormat() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/articles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/articles").param("size", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("size"));
        mvc.perform(patch("/api/articles/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/articles").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
        mvc.perform(get("/api/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
