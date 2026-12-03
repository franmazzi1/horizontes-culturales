package com.horizontesculturales.backend.dto;

import java.util.List;

import com.horizontesculturales.backend.model.Persona;

public record PersonaResponse(
    Long id,
    String nombre,
    String referencia,
    List<MultimediaResponse> multimedia
) {

    public static PersonaResponse desde(Persona persona) {
        List<MultimediaResponse> multimedia = persona.getMultimedia().stream()
            .map(MultimediaResponse::desde)
            .toList();

        return new PersonaResponse(
            persona.getId(),
            persona.getNombre(),
            persona.getReferencia(),
            multimedia
        );
    }
}