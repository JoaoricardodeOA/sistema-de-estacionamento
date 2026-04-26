package br.com.estacionamento.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CAMINHONETE")
public class Caminhonete extends Veiculo {

    public Caminhonete() {}

    public Caminhonete(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    protected BigDecimal getMultiplicador() {
        return new BigDecimal("1.50");
    }

    @Override
    public String getTipo() {
        return "CAMINHONETE";
    }
}
