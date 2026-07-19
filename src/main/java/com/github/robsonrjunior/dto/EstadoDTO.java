package com.github.robsonrjunior.dto;

import com.github.robsonrjunior.Estado;

public record EstadoDTO(Integer codigoIbge, String nome, String sigla) {

    public static EstadoDTO from(Estado estado) {
        return new EstadoDTO(estado.codigoIbge, estado.nome, estado.sigla);
    }

}
