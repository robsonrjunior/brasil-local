package com.github.robsonrjunior.provider.brasilapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.robsonrjunior.provider.MunicipioExterno;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrasilApiMunicipio(String nome, @JsonProperty("codigo_ibge") String codigoIbge) {

    public MunicipioExterno toExterno() {
        return new MunicipioExterno(Integer.valueOf(codigoIbge), nome);
    }

}
