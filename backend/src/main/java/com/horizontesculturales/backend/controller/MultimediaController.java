package com.horizontesculturales.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.horizontesculturales.backend.dto.MultimediaRequest;
import com.horizontesculturales.backend.dto.MultimediaResponse;
import com.horizontesculturales.backend.service.MultimediaService;

import jakarta.validation.Valid;

@RestController
public class MultimediaController {

    private final MultimediaService multimediaService;

    public MultimediaController(MultimediaService multimediaService) {
        this.multimediaService = multimediaService;
    }

    @PostMapping("/eventos/{eventoId}/multimedia")
    @ResponseStatus(HttpStatus.CREATED)
    public MultimediaResponse agregarAEvento(@PathVariable Long eventoId,
                                             @Valid @RequestBody MultimediaRequest request) {
        return MultimediaResponse.desde(multimediaService.agregarAEvento(eventoId, request));
    }

    @PostMapping("/talleres/{tallerId}/multimedia")
    @ResponseStatus(HttpStatus.CREATED)
    public MultimediaResponse agregarATaller(@PathVariable Long tallerId,
                                             @Valid @RequestBody MultimediaRequest request) {
        return MultimediaResponse.desde(multimediaService.agregarATaller(tallerId, request));
    }

    @PostMapping("/novedades/{novedadId}/multimedia")
    @ResponseStatus(HttpStatus.CREATED)
    public MultimediaResponse agregarANovedad(@PathVariable Long novedadId,
                                              @Valid @RequestBody MultimediaRequest request) {
        return MultimediaResponse.desde(multimediaService.agregarANovedad(novedadId, request));
    }

    @PostMapping("/personas/{personaId}/multimedia")
    @ResponseStatus(HttpStatus.CREATED)
    public MultimediaResponse agregarAPersona(@PathVariable Long personaId,
                                              @Valid @RequestBody MultimediaRequest request) {
        return MultimediaResponse.desde(multimediaService.agregarAPersona(personaId, request));
    }

    @DeleteMapping("/multimedia/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        multimediaService.eliminar(id);
    }
}