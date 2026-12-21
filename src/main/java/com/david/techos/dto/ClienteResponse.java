package com.david.techos.dto;

import com.david.techos.model.Cliente;

public record ClienteResponse(Long id, String nome, String telefone, String cep,
                              String logradouro, String bairro, String cidade, String uf) {
    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getTelefone(), c.getCep(),
                c.getLogradouro(), c.getBairro(), c.getCidade(), c.getUf());
    }
}