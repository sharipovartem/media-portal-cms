package ru.mediaportal.cms.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VideoApiIT extends AbstractIntegrationTest {

    private static final String VIDEO = """
            {"title":"Ролик","url":"https://example.com/v.mp4","durationSeconds":120}""";

    @Test
    void fullCrudCycle() throws Exception {
        long id = create("/api/videos", VIDEO);
        mvc.perform(get("/api/videos/{id}", id)).andExpect(jsonPath("$.durationSeconds").value(120));

        mvc.perform(put("/api/videos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(VIDEO.replace("120", "90")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/videos/{id}", id)).andExpect(jsonPath("$.durationSeconds").value(90));

        mvc.perform(delete("/api/videos/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/videos/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidUrlAndDurationAreRejected() throws Exception {
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"url\":\"ftp://example.com\",\"durationSeconds\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.length()").value(2));
    }

    @Test
    void idOfAnotherContentTypeIsNotFound() throws Exception {
        long id = create("/api/videos", VIDEO);

        mvc.perform(get("/api/articles/{id}", id)).andExpect(status().isNotFound());
    }
}
