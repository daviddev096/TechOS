package com.david.techos.dto;

import com.david.techos.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrdemRequest(
        @NotNull Long clienteId,
        @NotBlank String equipamento,
        @NotBlank String descricao,
        @NotNull Prioridade prioridade) {}