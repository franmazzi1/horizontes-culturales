package com.horizontesculturales.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.horizontesculturales.backend.model.Multimedia;

public interface MultimediaRepository extends JpaRepository<Multimedia, Long> {

    boolean existsByUrl(String url);

    @Query("select m.url from Multimedia m")
    List<String> findAllUrls();
}