package ru.mediaportal.cms.exception;

import ru.mediaportal.cms.entity.ContentType;

public class ContentNotFoundException extends RuntimeException {

    public ContentNotFoundException(ContentType type, Long id) {
        super("%s с id=%d не найден".formatted(label(type), id));
    }

    private static String label(ContentType type) {
        return switch (type) {
            case ARTICLE -> "Материал типа «статья»";
            case VIDEO -> "Материал типа «видео»";
            case PODCAST -> "Материал типа «подкаст»";
        };
    }
}
