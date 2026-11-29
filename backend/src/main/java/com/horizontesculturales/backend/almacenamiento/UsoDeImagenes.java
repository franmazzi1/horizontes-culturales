package com.horizontesculturales.backend.almacenamiento;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.horizontesculturales.backend.repository.CategoriaEventoRepository;
import com.horizontesculturales.backend.repository.MultimediaRepository;

@Component
public class UsoDeImagenes {

    private final MultimediaRepository multimediaRepository;
    private final CategoriaEventoRepository categoriaEventoRepository;

    public UsoDeImagenes(MultimediaRepository multimediaRepository,
                         CategoriaEventoRepository categoriaEventoRepository) {
        this.multimediaRepository = multimediaRepository;
        this.categoriaEventoRepository = categoriaEventoRepository;
    }

    public boolean estaEnUso(String url) {
        return multimediaRepository.existsByUrl(url)
            || categoriaEventoRepository.existsByImagenUrl(url);
    }

    public Set<String> urlsEnUso() {
        Set<String> urls = new HashSet<>(multimediaRepository.findAllUrls());
        urls.addAll(categoriaEventoRepository.findAllImagenUrls());
        return urls;
    }
}
