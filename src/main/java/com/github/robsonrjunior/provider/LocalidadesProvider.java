package com.github.robsonrjunior.provider;

import java.util.List;

public interface LocalidadesProvider {

    List<UfExterna> buscarUfs();

    List<MunicipioExterno> buscarMunicipios(String siglaUf);

}
