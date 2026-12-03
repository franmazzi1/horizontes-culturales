package com.horizontesculturales.backend.service;

import java.util.function.Consumer;

import org.springframework.stereotype.Service;

import com.horizontesculturales.backend.almacenamiento.AlmacenamientoImagenes;
import com.horizontesculturales.backend.almacenamiento.UsoDeImagenes;
import com.horizontesculturales.backend.dto.MultimediaRequest;
import com.horizontesculturales.backend.exception.EntradaInvalidaException;
import com.horizontesculturales.backend.exception.RecursoNoEncontradoException;
import com.horizontesculturales.backend.model.Evento;
import com.horizontesculturales.backend.model.Multimedia;
import com.horizontesculturales.backend.model.Novedad;
import com.horizontesculturales.backend.model.Persona;
import com.horizontesculturales.backend.model.Taller;
import com.horizontesculturales.backend.model.TipoMultimedia;
import com.horizontesculturales.backend.repository.MultimediaRepository;
import com.horizontesculturales.backend.util.Enlaces;

@Service
public class MultimediaService {

    private final MultimediaRepository multimediaRepository;
    private final EventoService eventoService;
    private final TallerService tallerService;
    private final NovedadService novedadService;
    private final PersonaService personaService;
    private final AlmacenamientoImagenes almacenamiento;
    private final UsoDeImagenes usoDeImagenes;

    public MultimediaService(MultimediaRepository multimediaRepository,
                             EventoService eventoService,
                             TallerService tallerService,
                             NovedadService novedadService,
                             PersonaService personaService,
                             AlmacenamientoImagenes almacenamiento,
                             UsoDeImagenes usoDeImagenes) {
        this.multimediaRepository = multimediaRepository;
        this.eventoService = eventoService;
        this.tallerService = tallerService;
        this.novedadService = novedadService;
        this.personaService = personaService;
        this.almacenamiento = almacenamiento;
        this.usoDeImagenes = usoDeImagenes;
    }

    public Multimedia agregarAEvento(Long eventoId, MultimediaRequest request) {
        validarEnlace(request);
        Evento evento = eventoService.obtenerPorId(eventoId);
        return guardar(request, multimedia -> multimedia.setEvento(evento));
    }

    public Multimedia agregarATaller(Long tallerId, MultimediaRequest request) {
        validarEnlace(request);
        Taller taller = tallerService.obtenerPorId(tallerId);
        return guardar(request, multimedia -> multimedia.setTaller(taller));
    }

    public Multimedia agregarANovedad(Long novedadId, MultimediaRequest request) {
        validarEnlace(request);
        Novedad novedad = novedadService.obtenerPorId(novedadId);
        return guardar(request, multimedia -> multimedia.setNovedad(novedad));
    }

    public Multimedia agregarAPersona(Long personaId, MultimediaRequest request) {
        validarEnlace(request);
        Persona persona = personaService.obtenerPorId(personaId);
        return guardar(request, multimedia -> multimedia.setPersona(persona));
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

    private Multimedia guardar(MultimediaRequest request, Consumer<Multimedia> asignarDueno) {
        Multimedia multimedia = new Multimedia(request.url(), request.tipo());
        asignarDueno.accept(multimedia);
        return multimediaRepository.save(multimedia);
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