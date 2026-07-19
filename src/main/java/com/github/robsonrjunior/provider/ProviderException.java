package com.github.robsonrjunior.provider;

public class ProviderException extends RuntimeException {

    public ProviderException(String operacao, String siglaUf, Throwable causa) {
        super(montarMensagem(operacao, siglaUf, causa), causa);
    }

    private static String montarMensagem(String operacao, String siglaUf, Throwable causa) {
        String contexto = siglaUf == null ? operacao : operacao + " da UF " + siglaUf;
        return "Falha na operação '" + contexto + "': " + causa.getMessage();
    }

}
