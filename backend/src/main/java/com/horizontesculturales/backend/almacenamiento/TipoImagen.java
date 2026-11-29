package com.horizontesculturales.backend.almacenamiento;

import java.util.Optional;

public enum TipoImagen {

    JPEG("jpg"),
    PNG("png"),
    WEBP("webp");

    private final String extension;

    TipoImagen(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }

    // Mira los primeros bytes del archivo (su "firma"), no el nombre ni lo que declara el navegador.
    public static Optional<TipoImagen> detectar(byte[] datos) {
        if (datos == null) {
            return Optional.empty();
        }
        if (datos.length >= 3
                && (datos[0] & 0xFF) == 0xFF && (datos[1] & 0xFF) == 0xD8 && (datos[2] & 0xFF) == 0xFF) {
            return Optional.of(JPEG);
        }
        if (datos.length >= 8
                && (datos[0] & 0xFF) == 0x89 && datos[1] == 'P' && datos[2] == 'N' && datos[3] == 'G'
                && datos[4] == 0x0D && datos[5] == 0x0A && datos[6] == 0x1A && datos[7] == 0x0A) {
            return Optional.of(PNG);
        }
        if (datos.length >= 12
                && datos[0] == 'R' && datos[1] == 'I' && datos[2] == 'F' && datos[3] == 'F'
                && datos[8] == 'W' && datos[9] == 'E' && datos[10] == 'B' && datos[11] == 'P') {
            return Optional.of(WEBP);
        }
        return Optional.empty();
    }
}