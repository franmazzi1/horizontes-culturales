package com.horizontesculturales.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.horizontesculturales.backend.model.CategoriaEvento;

public interface CategoriaEventoRepository extends JpaRepository<CategoriaEvento, Long> {

    boolean existsByImagenUrl(String imagenUrl);

    @Query("select c.imagenUrl from CategoriaEvento c where c.imagenUrl is not null")
    List<String> findAllImagenUrls();
}