package com.david.techos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ClienteRequest(
        @NotBlank String nome,
        @NotBlank String telefone,
        @Pattern(regexp = "\\d{8}", message = "CEP deve ter 8 dígitos") String cep) {}