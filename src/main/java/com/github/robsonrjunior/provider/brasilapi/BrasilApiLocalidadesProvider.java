package com.github.robsonrjunior.provider.brasilapi;

import com.github.robsonrjunior.provider.LocalidadesProvider;
import com.github.robsonrjunior.provider.MunicipioExterno;
import com.github.robsonrjunior.provider.ProviderException;
import com.github.robsonrjunior.provider.UfExterna;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class BrasilApiLocalidadesProvider implements LocalidadesProvider {

    private final BrasilApiClient client;

    public BrasilApiLocalidadesProvider(@RestClient BrasilApiClient client) {
        this.client = client;
    }

    @Override
    public List<UfExterna> buscarUfs() {
        try {
            return client.buscarUfs()
                    .stream()
                    .map(BrasilApiUf::toExterna)
                    .toList();
        } catch (RuntimeException e) {
            throw new ProviderException("buscar UFs", null, e);
        }
    }

    @Override
    public List<MunicipioExterno> buscarMunicipios(String siglaUf) {
        try {
            return client.buscarMunicipios(siglaUf)
                    .stream()
                    .map(BrasilApiMunicipio::toExterno)
                    .toList();
        } catch (RuntimeException e) {
            throw new ProviderException("buscar municípios", siglaUf, e);
        }
    }

}
