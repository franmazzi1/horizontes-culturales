package com.horizontesculturales.backend.dto;

public record UsuarioActualResponse(
    String email,
    String rol,
    boolean passwordProvisoria
) {}