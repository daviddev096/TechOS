package com.david.techos.dto;

import com.david.techos.model.StatusOrdem;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull StatusOrdem status) {}