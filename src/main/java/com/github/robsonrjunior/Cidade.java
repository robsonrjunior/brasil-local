package com.github.robsonrjunior;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cidade")
public class Cidade extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public Integer codigoIbge;

    @Column(nullable = false)
    public String nome;

    @ManyToOne(optional = false)
    public Estado estado;

}
