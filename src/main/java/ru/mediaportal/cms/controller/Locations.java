package ru.mediaportal.cms.controller;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** Адрес созданного ресурса для заголовка Location. */
final class Locations {

    private Locations() {
    }

    static URI of(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
