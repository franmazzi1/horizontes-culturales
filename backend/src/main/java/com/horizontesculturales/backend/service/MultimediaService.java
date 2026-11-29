package com.horizontesculturales.backend.service;

import org.springframework.stereotype.Service;

import com.horizontesculturales.backend.almacenamiento.AlmacenamientoImagenes;
import com.horizontesculturales.backend.almacenamiento.UsoDeImagenes;
import com.horizontesculturales.backend.dto.MultimediaRequest;
import com.horizontesculturales.backend.exception.EntradaInvalidaException;
import com.horizontesculturales.backend.exception.RecursoNoEncontradoException;
import com.horizontesculturales.backend.model.Evento;
import com.horizontesculturales.backend.model.Multimedia;
import com.horizontesculturales.backend.model.TipoMultimedia;
import com.horizontesculturales.backend.repository.MultimediaRepository;
import com.horizontesculturales.backend.util.Enlaces;

@Service
public class MultimediaService {

    private final MultimediaRepository multimediaRepository;
    private final EventoService eventoService;
    private final AlmacenamientoImagenes almacenamiento;
    private final UsoDeImagenes usoDeImagenes;

    public MultimediaService(MultimediaRepository multimediaRepository,
                             EventoService eventoService,
                             AlmacenamientoImagenes almacenamiento,
                             UsoDeImagenes usoDeImagenes) {
        this.multimediaRepository = multimediaRepository;
        this.eventoService = eventoService;
        this.almacenamiento = almacenamiento;
        this.usoDeImagenes = usoDeImagenes;
    }

    public Multimedia agregarAEvento(Long eventoId, MultimediaRequest request) {
        validarEnlace(request);
        Evento evento = eventoService.obtenerPorId(eventoId);

        Multimedia multimedia = new Multimedia(request.url(), request.tipo());
        multimedia.setEvento(evento);
        return multimediaRepository.save(multimedia);
    }

    public void eliminar(Long id) {
        Multimedia multimedia = multimediaRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Multimedia", id));
        multimediaRepository.delete(multimedia);

        if (multimedia.getTipo() == TipoMultimedia.IMAGEN
                && !usoDeImagenes.estaEnUso(multimedia.getUrl())) {
            almacenamiento.eliminar(multimedia.getUrl());
        }
    }

    private void validarEnlace(MultimediaRequest request) {
        if (request.tipo() == TipoMultimedia.VIDEO && !Enlaces.esDeVideoPermitido(request.url())) {
            throw new EntradaInvalidaException("url", "Pegá un enlace de YouTube, Vimeo o Instagram");
        }
        if (request.tipo() == TipoMultimedia.IMAGEN && !almacenamiento.existe(request.url())) {
            throw new EntradaInvalidaException("url", "La imagen no existe: subila primero desde el formulario");
        }
    }
}