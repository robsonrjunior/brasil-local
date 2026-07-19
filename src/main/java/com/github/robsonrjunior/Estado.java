package com.github.robsonrjunior;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "estado")
public class Estado extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public Integer codigoIbge;

    @Column(nullable = false)
    public String nome;

    @Column(length = 2, unique = true, nullable = false)
    public String sigla;

}
