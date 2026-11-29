package com.horizontesculturales.backend.almacenamiento;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LimpiezaDeImagenes {

    private static final Logger log = LoggerFactory.getLogger(LimpiezaDeImagenes.class);

    private final AlmacenamientoImagenes almacenamiento;
    private final UsoDeImagenes uso;
    private final Duration antiguedadMinima;

    public LimpiezaDeImagenes(AlmacenamientoImagenes almacenamiento,
                              UsoDeImagenes uso,
                              @Value("${almacenamiento.limpieza-antiguedad-horas}") long horas) {
        this.almacenamiento = almacenamiento;
        this.uso = uso;
        this.antiguedadMinima = Duration.ofHours(horas);
    }

    @Scheduled(cron = "${almacenamiento.limpieza-cron}", zone = "America/Argentina/Buenos_Aires")
    public void limpiar() {
        int borradas = almacenamiento.eliminarHuerfanas(uso.urlsEnUso(), antiguedadMinima);
        if (borradas > 0) {
            log.info("Limpieza de imagenes: se borraron {} archivos sin usar", borradas);
        }
    }
}