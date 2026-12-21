package com.david.techos.service;

import com.david.techos.dto.OrdemRequest;
import com.david.techos.exception.NaoEncontradoException;
import com.david.techos.exception.RegraNegocioException;
import com.david.techos.model.OrdemServico;
import com.david.techos.model.StatusOrdem;
import com.david.techos.repository.OrdemServicoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final ClienteService clienteService;

    public OrdemServicoService(OrdemServicoRepository repository, ClienteService clienteService) {
        this.repository = repository;
        this.clienteService = clienteService;
    }

    @Transactional
    public OrdemServico criar(OrdemRequest req) {
        OrdemServico o = new OrdemServico();
        o.setCliente(clienteService.buscar(req.clienteId()));
        o.setEquipamento(req.equipamento());
        o.setDescricao(req.descricao());
        o.setPrioridade(req.prioridade());
        o.setStatus(StatusOrdem.ABERTA);
        o.setDataAbertura(LocalDateTime.now());
        return repository.save(o);
    }

    @Transactional(readOnly = true)
    public Page<OrdemServico> listar(StatusOrdem status, Pageable pageable) {
        Page<OrdemServico> page = (status == null)
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        page.forEach(o -> o.getCliente().getNome());
        return page;
    }

    @Transactional(readOnly = true)
    public OrdemServico buscar(Long id) {
        OrdemServico o = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Ordem " + id + " não encontrada"));
        o.getCliente().getNome();
        return o;
    }

    @Transactional
    public OrdemServico mudarStatus(Long id, StatusOrdem novo) {
        OrdemServico o = buscar(id);
        if (!o.getStatus().podeIrPara(novo)) {
            throw new RegraNegocioException(
                    "Transição inválida: " + o.getStatus() + " -> " + novo);
        }
        o.setStatus(novo);
        if (novo == StatusOrdem.CONCLUIDA) {
            o.setDataConclusao(LocalDateTime.now());
        }
        return repository.save(o);
    }
}