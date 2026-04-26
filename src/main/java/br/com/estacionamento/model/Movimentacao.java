package br.com.estacionamento.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "movimentacoes")
public class Movimentacao {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @Column(name = "data_entrada", nullable = false)
    private LocalDateTime dataEntrada;

    @Column(name = "data_saida")
    private LocalDateTime dataSaida;

    @Column(name = "valor_pago", precision = 10, scale = 2)
    private BigDecimal valorPago;

    public Movimentacao() {}

    public Movimentacao(Veiculo veiculo, Vaga vaga, LocalDateTime dataEntrada) {
        this.veiculo = veiculo;
        this.vaga = vaga;
        this.dataEntrada = dataEntrada;
    }

    public void registrarSaida(LocalDateTime dataSaida) {
        this.dataSaida = dataSaida;
        long horas = Math.max(1, (long) Math.ceil(
                Duration.between(dataEntrada, dataSaida).toMinutes() / 60.0));
        this.valorPago = veiculo.calcularValor(horas);
    }

    public Long getId() { return id; }
    public Veiculo getVeiculo() { return veiculo; }
    public Vaga getVaga() { return vaga; }
    public LocalDateTime getDataEntrada() { return dataEntrada; }
    public LocalDateTime getDataSaida() { return dataSaida; }
    public BigDecimal getValorPago() { return valorPago; }

    @Override
    public String toString() {
        String saida = dataSaida == null ? "----" : dataSaida.format(FMT);
        String valor = valorPago == null ? "----" : "R$ " + valorPago;
        return String.format("[%d] %s | Vaga %d | Entrada: %s | Saida: %s | %s",
                id, veiculo.getPlaca(), vaga.getNumero(),
                dataEntrada.format(FMT), saida, valor);
    }
}
