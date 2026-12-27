package com.david.techos.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusOrdemTest {

    @Test
    void abertaPodeIrParaEmAndamento() {
        assertTrue(StatusOrdem.ABERTA.podeIrPara(StatusOrdem.EM_ANDAMENTO));
    }

    @Test
    void abertaNaoPodeIrDiretoParaConcluida() {
        assertFalse(StatusOrdem.ABERTA.podeIrPara(StatusOrdem.CONCLUIDA));
    }

    @Test
    void emAndamentoNaoVoltaParaAberta() {
        assertFalse(StatusOrdem.EM_ANDAMENTO.podeIrPara(StatusOrdem.ABERTA));
    }

    @ParameterizedTest
    @EnumSource(StatusOrdem.class)
    void concluidaNaoMudaParaNenhumStatus(StatusOrdem destino) {
        assertFalse(StatusOrdem.CONCLUIDA.podeIrPara(destino));
    }

    @ParameterizedTest
    @EnumSource(StatusOrdem.class)
    void canceladaNaoMudaParaNenhumStatus(StatusOrdem destino) {
        assertFalse(StatusOrdem.CANCELADA.podeIrPara(destino));
    }
}