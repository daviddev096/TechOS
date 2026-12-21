package com.david.techos.dto;

import com.david.techos.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrdemRequest(
        @NotNull(message = "Cliente é obrigatório") Long clienteId,
        @NotBlank(message = "Equipamento é obrigatório") String equipamento,
        @NotBlank(message = "Descrição é obrigatória") String descricao,
        @NotNull(message = "Prioridade é obrigatória") Prioridade prioridade) {}