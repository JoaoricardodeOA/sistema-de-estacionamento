package br.com.estacionamento.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "veiculos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Veiculo {

    private static final BigDecimal PRIMEIRA_HORA = new BigDecimal("5.00");
    private static final BigDecimal HORA_ADICIONAL = new BigDecimal("3.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Column(nullable = false, length = 40)
    private String cor;

    protected Veiculo() {}

    protected Veiculo(String placa, String modelo, String cor) {
        this.placa = placa;
        this.modelo = modelo;
        this.cor = cor;
    }

    public BigDecimal calcularValor(long horas) {
        if (horas <= 0) {
            horas = 1;
        }
        BigDecimal total = PRIMEIRA_HORA.add(HORA_ADICIONAL.multiply(BigDecimal.valueOf(horas - 1)));
        return total.multiply(getMultiplicador()).setScale(2, RoundingMode.HALF_UP);
    }

    protected abstract BigDecimal getMultiplicador();

    public abstract String getTipo();

    public Long getId() { return id; }
    public String getPlaca() { return placa; }
    public String getModelo() { return modelo; }
    public String getCor() { return cor; }

    public void setPlaca(String placa) { this.placa = placa; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public void setCor(String cor) { this.cor = cor; }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | %s", id, placa, modelo, cor, getTipo());
    }
}
