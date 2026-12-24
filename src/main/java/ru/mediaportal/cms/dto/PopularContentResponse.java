package ru.mediaportal.cms.dto;

import ru.mediaportal.cms.entity.ContentType;

public record PopularContentResponse(Long id, ContentType type, String title, long views) {
}
