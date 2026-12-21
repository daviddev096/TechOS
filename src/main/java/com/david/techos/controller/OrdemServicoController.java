package com.david.techos.controller;

import com.david.techos.dto.*;
import com.david.techos.model.StatusOrdem;
import com.david.techos.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemResponse criar(@RequestBody @Valid OrdemRequest req) {
        return OrdemResponse.de(service.criar(req));
    }

    @GetMapping
    public Page<OrdemResponse> listar(@RequestParam(required = false) StatusOrdem status,
                                      Pageable pageable) {
        return service.listar(status, pageable).map(OrdemResponse::de);
    }

    @GetMapping("/{id}")
    public OrdemResponse buscar(@PathVariable Long id) {
        return OrdemResponse.de(service.buscar(id));
    }

    @PatchMapping("/{id}/status")
    public OrdemResponse mudarStatus(@PathVariable Long id, @RequestBody @Valid StatusRequest req) {
        return OrdemResponse.de(service.mudarStatus(id, req.status()));
    }
}