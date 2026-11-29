package com.horizontesculturales.backend.almacenamiento;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.horizontesculturales.backend.exception.EntradaInvalidaException;

@Service
public class AlmacenamientoImagenes {

    public static final String PREFIJO_URL = "/uploads/";
    private static final int TAMANO_MAXIMO_BYTES = 5 * 1024 * 1024;
    private static final Pattern NOMBRE_VALIDO = Pattern.compile(
        "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)$");

    private final Path directorio;

    public AlmacenamientoImagenes(@Value("${almacenamiento.directorio}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.directorio);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de imagenes: " + this.directorio, e);
        }
    }

    public String guardar(byte[] contenido) {
        if (contenido == null || contenido.length == 0) {
            throw new EntradaInvalidaException("archivo", "Elegí una imagen para subir");
        }
        if (contenido.length > TAMANO_MAXIMO_BYTES) {
            throw new EntradaInvalidaException("archivo", "La imagen es demasiado grande (máximo 5 MB)");
        }
        TipoImagen tipo = TipoImagen.detectar(contenido).orElseThrow(() ->
            new EntradaInvalidaException("archivo", "El archivo tiene que ser una imagen JPG, PNG o WebP"));

        String nombre = UUID.randomUUID() + "." + tipo.extension();
        try {
            Files.write(directorio.resolve(nombre), contenido, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la imagen", e);
        }
        return PREFIJO_URL + nombre;
    }

    public boolean existe(String url) {
        Path ruta = rutaDe(url);
        return ruta != null && Files.isRegularFile(ruta);
    }

    public void eliminar(String url) {
        Path ruta = rutaDe(url);
        if (ruta == null) {
            return;
        }
        try {
            Files.deleteIfExists(ruta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo borrar la imagen", e);
        }
    }

    // Borra los archivos de la carpeta que ninguna fila de la base usa y que tienen
    // mas de "antiguedadMinima". Solo toca archivos con el nombre que ponemos nosotros.
    public int eliminarHuerfanas(Set<String> urlsEnUso, Duration antiguedadMinima) {
        Instant limite = Instant.now().minus(antiguedadMinima);
        int borradas = 0;
        try (Stream<Path> contenido = Files.list(directorio)) {
            List<Path> archivos = contenido.toList();
            for (Path archivo : archivos) {
                String nombre = archivo.getFileName().toString();
                if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
                    continue;
                }
                if (urlsEnUso.contains(PREFIJO_URL + nombre)) {
                    continue;
                }
                if (Files.getLastModifiedTime(archivo).toInstant().isAfter(limite)) {
                    continue;
                }
                if (Files.deleteIfExists(archivo)) {
                    borradas++;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo revisar la carpeta de imagenes", e);
        }
        return borradas;
    }

    // Convierte "/uploads/<nombre>" en una ruta del disco, o null si la direccion no es valida.
    private Path rutaDe(String url) {
        if (url == null || !url.startsWith(PREFIJO_URL)) {
            return null;
        }
        String nombre = url.substring(PREFIJO_URL.length());
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            return null;
        }
        return directorio.resolve(nombre);
    }
}