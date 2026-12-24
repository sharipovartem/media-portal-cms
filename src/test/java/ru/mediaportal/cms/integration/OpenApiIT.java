package ru.mediaportal.cms.integration;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OpenApiIT extends AbstractIntegrationTest {

    @Test
    void specificationDescribesEndpointsAndErrors() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/articles'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/videos/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/podcasts'].post.responses['400']").exists())
                .andExpect(jsonPath("$.components.schemas.ApiError").exists())
                .andExpect(jsonPath("$.components.schemas.FieldViolation").exists());
    }
}
