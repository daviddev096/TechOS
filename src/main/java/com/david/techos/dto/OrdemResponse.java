package com.david.techos.dto;

import com.david.techos.model.OrdemServico;
import com.david.techos.model.Prioridade;
import com.david.techos.model.StatusOrdem;
import java.time.LocalDateTime;

public record OrdemResponse(Long id, Long clienteId, String clienteNome, String equipamento,
                            String descricao, StatusOrdem status, Prioridade prioridade,
                            LocalDateTime dataAbertura, LocalDateTime dataConclusao) {
    public static OrdemResponse de(OrdemServico o) {
        return new OrdemResponse(o.getId(), o.getCliente().getId(), o.getCliente().getNome(),
                o.getEquipamento(), o.getDescricao(), o.getStatus(), o.getPrioridade(),
                o.getDataAbertura(), o.getDataConclusao());
    }
}