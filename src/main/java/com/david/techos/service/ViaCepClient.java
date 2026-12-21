package com.david.techos.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ViaCepClient {

    private final RestClient restClient = RestClient.create("https://viacep.com.br/ws");

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Endereco(String logradouro, String bairro, String localidade, String uf, Boolean erro) {}

    public Endereco buscar(String cep) {
        try {
            Endereco e = restClient.get().uri("/{cep}/json/", cep).retrieve().body(Endereco.class);
            return (e == null || Boolean.TRUE.equals(e.erro())) ? null : e;
        } catch (Exception ex) {
            return null;
        }
    }
}