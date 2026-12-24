package ru.mediaportal.cms.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mediaportal.cms.exception.ApiError;

import java.time.Clock;

@Configuration
public class AppConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Media Portal CMS API")
                .version("1.0.0")
                .description("Управление статьями, видео и подкастами медиапортала"));
    }

    /** Добавляет в документацию ответы об ошибках, которые формирует GlobalExceptionHandler. */
    @Bean
    OpenApiCustomizer errorResponses() {
        return openApi -> {
            ModelConverters.getInstance().readAll(ApiError.class).forEach(openApi.getComponents()::addSchemas);
            openApi.getPaths().forEach((path, item) -> item.readOperations().forEach(operation -> {
                if (operation.getParameters() != null || operation.getRequestBody() != null) {
                    addError(operation, "400", "Невалидные данные");
                }
                if (path.contains("{id}")) {
                    addError(operation, "404", "Материал не найден");
                }
                if (path.equals("/api/popular")) {
                    addError(operation, "503", "Статистика временно недоступна");
                }
            }));
        };
    }

    private static void addError(Operation operation, String status, String description) {
        Schema<?> schema = new Schema<>().$ref("#/components/schemas/ApiError");
        operation.getResponses().addApiResponse(status, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType().schema(schema))));
    }
}
