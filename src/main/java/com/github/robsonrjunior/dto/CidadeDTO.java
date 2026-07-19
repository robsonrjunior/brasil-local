package com.github.robsonrjunior.dto;

import com.github.robsonrjunior.Cidade;

public record CidadeDTO(Integer codigoIbge, String nome, EstadoDTO estado) {

    public static CidadeDTO from(Cidade cidade) {
        return new CidadeDTO(cidade.codigoIbge, cidade.nome, EstadoDTO.from(cidade.estado));
    }

}
