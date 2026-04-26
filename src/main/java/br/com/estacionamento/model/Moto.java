package br.com.estacionamento.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("MOTO")
public class Moto extends Veiculo {

    public Moto() {}

    public Moto(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    protected BigDecimal getMultiplicador() {
        return new BigDecimal("0.50");
    }

    @Override
    public String getTipo() {
        return "MOTO";
    }
}
