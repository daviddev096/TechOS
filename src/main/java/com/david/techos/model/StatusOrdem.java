package com.david.techos.model;

public enum StatusOrdem {
    ABERTA, EM_ANDAMENTO, CONCLUIDA, CANCELADA;

    public boolean podeIrPara(StatusOrdem novo) {
        return switch (this) {
            case ABERTA -> novo == EM_ANDAMENTO || novo == CANCELADA;
            case EM_ANDAMENTO -> novo == CONCLUIDA || novo == CANCELADA;
            case CONCLUIDA, CANCELADA -> false;
        };
    }
}