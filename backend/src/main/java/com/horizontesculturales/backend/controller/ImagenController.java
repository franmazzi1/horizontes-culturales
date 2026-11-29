package com.horizontesculturales.backend.controller;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.horizontesculturales.backend.almacenamiento.AlmacenamientoImagenes;
import com.horizontesculturales.backend.dto.ImagenResponse;

@RestController
@RequestMapping("/imagenes")
public class ImagenController {

    private final AlmacenamientoImagenes almacenamiento;

    public ImagenController(AlmacenamientoImagenes almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImagenResponse subir(@RequestParam("archivo") MultipartFile archivo) throws IOException {
        return new ImagenResponse(almacenamiento.guardar(archivo.getBytes()));
    }
}