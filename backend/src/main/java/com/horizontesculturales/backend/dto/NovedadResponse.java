package com.horizontesculturales.backend.dto;

import java.time.LocalDate;
import java.util.List;

import com.horizontesculturales.backend.model.Novedad;

public record NovedadResponse(
    Long id,
    String titulo,
    String contenido,
    LocalDate fecha,
    boolean destacado,
    Long eventoId,
    List<MultimediaResponse> multimedia
) {

    public static NovedadResponse desde(Novedad novedad) {
        Long eventoId = novedad.getEvento() != null ? novedad.getEvento().getId() : null;

        List<MultimediaResponse> multimedia = novedad.getMultimedia().stream()
            .map(MultimediaResponse::desde)
            .toList();

        return new NovedadResponse(
            novedad.getId(),
            novedad.getTitulo(),
            novedad.getContenido(),
            novedad.getFecha(),
            novedad.estaDestacada(),
            eventoId,
            multimedia
        );
    }
}
