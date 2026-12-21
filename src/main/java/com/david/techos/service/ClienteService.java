package com.david.techos.service;

import com.david.techos.dto.ClienteRequest;
import com.david.techos.exception.NaoEncontradoException;
import com.david.techos.model.Cliente;
import com.david.techos.repository.ClienteRepository;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final ViaCepClient viaCep;

    public ClienteService(ClienteRepository repository, ViaCepClient viaCep) {
        this.repository = repository;
        this.viaCep = viaCep;
    }

    public Cliente criar(ClienteRequest req) {
        Cliente c = new Cliente();
        c.setNome(req.nome());
        c.setTelefone(req.telefone());
        c.setCep(req.cep());
        if (req.cep() != null) {
            var end = viaCep.buscar(req.cep());
            if (end != null) {
                c.setLogradouro(end.logradouro());
                c.setBairro(end.bairro());
                c.setCidade(end.localidade());
                c.setUf(end.uf());
            }
        }
        return repository.save(c);
    }

    public Cliente buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente " + id + " não encontrado"));
    }
}