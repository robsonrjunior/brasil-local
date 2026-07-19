package com.github.robsonrjunior.service;

public class ColetaUfsException extends RuntimeException {

    public ColetaUfsException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
