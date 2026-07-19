package com.github.robsonrjunior.dto;

public record ImportacaoUfDTO(String uf, boolean estadoImportado, boolean cidadesImportadas,
                              int totalCidades, String erro) {
}
