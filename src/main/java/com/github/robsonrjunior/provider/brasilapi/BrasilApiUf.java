package com.github.robsonrjunior.provider.brasilapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.github.robsonrjunior.provider.UfExterna;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrasilApiUf(Integer id, String sigla, String nome) {

    public UfExterna toExterna() {
        return new UfExterna(id, sigla, nome);
    }

}
