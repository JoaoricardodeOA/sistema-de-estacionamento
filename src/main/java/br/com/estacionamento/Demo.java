package br.com.estacionamento;

import br.com.estacionamento.infra.JPAUtil;
import br.com.estacionamento.model.Estacionamento;
import br.com.estacionamento.model.Movimentacao;
import br.com.estacionamento.model.Vaga;
import br.com.estacionamento.model.Veiculo;
import br.com.estacionamento.service.VeiculoService;

import java.time.LocalDateTime;

/**
 * Demonstracao nao-interativa: exercita todos os requisitos do enunciado
 * (1 a 6 + validacoes obrigatorias) e imprime os resultados no terminal.
 */
public class Demo {

    public static void main(String[] args) {
        try {
            VeiculoService veiculoService = new VeiculoService();
            Estacionamento estacionamento = new Estacionamento(10);

            estacionamento.abrir();

            titulo("1) CADASTRO DE VEICULOS");
            Veiculo carro = veiculoService.cadastrar("ABC1A23", "Gol", "Branco", "CARRO");
            Veiculo moto  = veiculoService.cadastrar("MOT1234", "CG 160", "Vermelho", "MOTO");
            Veiculo caminh = veiculoService.cadastrar("CAM5678", "Hilux", "Preto", "CAMINHONETE");
            print("Cadastrado: " + carro);
            print("Cadastrado: " + moto);
            print("Cadastrado: " + caminh);

            titulo("2) VALIDACAO - PLACA DUPLICADA (deve falhar)");
            tentar(() -> veiculoService.cadastrar("ABC1A23", "Outro", "Azul", "CARRO"));

            titulo("3) VALIDACAO - TIPO INVALIDO (deve falhar)");
            tentar(() -> veiculoService.cadastrar("XPT9999", "Bike", "Verde", "BICICLETA"));

            LocalDateTime entrada = LocalDateTime.of(2026, 4, 24, 8, 0);
            LocalDateTime saidaCarro = entrada.plusHours(3);
            LocalDateTime saidaMoto = entrada.plusHours(2);
            LocalDateTime saidaCaminhonete = entrada.plusHours(4);

            titulo("4) REGISTRAR ENTRADAS (data informada pelo usuario)");
            Movimentacao m1 = estacionamento.registrarEntrada("ABC1A23", 1, entrada);
            Movimentacao m2 = estacionamento.registrarEntrada("MOT1234", 2, entrada);
            Movimentacao m3 = estacionamento.registrarEntrada("CAM5678", 3, entrada);
            print("Entrada: " + m1);
            print("Entrada: " + m2);
            print("Entrada: " + m3);

            titulo("5) VALIDACAO - VEICULO JA ESTACIONADO (deve falhar)");
            tentar(() -> estacionamento.registrarEntrada("ABC1A23", 4, entrada));

            titulo("6) VALIDACAO - VAGA JA OCUPADA (deve falhar)");
            estacionamento.registrarSaida("MOT1234", entrada.plusHours(1));
            tentar(() -> estacionamento.registrarEntrada("MOT1234", 1, entrada));
            estacionamento.registrarEntrada("MOT1234", 2, entrada);

            titulo("7) VALIDACAO - VEICULO NAO CADASTRADO (deve falhar)");
            tentar(() -> estacionamento.registrarEntrada("XYZ9999", 4, entrada));

            titulo("7b) VALIDACAO - SAIDA ANTES DA ENTRADA (deve falhar)");
            tentar(() -> estacionamento.registrarSaida("ABC1A23", entrada.minusHours(1)));

            titulo("7c) BUG REPRODUZIDO - vaga ocupada NAO deve aparecer em vagas livres");
            print("Vagas livres apos entradas nas vagas 1, 2 e 3:");
            for (Vaga v : estacionamento.listarVagasLivres()) {
                if (v.getNumero() == 1 || v.getNumero() == 2 || v.getNumero() == 3) {
                    print("  [BUG!] " + v + " aparece como livre!");
                } else {
                    print("  - " + v);
                }
            }

            titulo("8) VEICULOS ESTACIONADOS AGORA");
            estacionamento.listarEstacionados().forEach(Demo::print);

            titulo("9) VAGAS LIVRES");
            for (Vaga v : estacionamento.listarVagasLivres()) {
                print("- " + v);
            }

            titulo("10) REGISTRAR SAIDAS (data informada + polimorfismo da cobranca)");
            Movimentacao s1 = estacionamento.registrarSaida("ABC1A23", saidaCarro);
            Movimentacao s2 = estacionamento.registrarSaida("MOT1234", saidaMoto);
            Movimentacao s3 = estacionamento.registrarSaida("CAM5678", saidaCaminhonete);
            print("CARRO       3h -> R$ " + s1.getValorPago()
                    + "  (5,00 + 2*3,00 = 11,00)");
            print("MOTO        2h -> R$ " + s2.getValorPago()
                    + "  (5,00 + 1*3,00 = 8,00 * 50% = 4,00)");
            print("CAMINHONETE 4h -> R$ " + s3.getValorPago()
                    + "  (5,00 + 3*3,00 = 14,00 * 150% = 21,00)");

            titulo("11) VALIDACAO - SAIDA SEM ENTRADA ABERTA (deve falhar)");
            tentar(() -> estacionamento.registrarSaida("ABC1A23", saidaCarro.plusHours(1)));

            titulo("12) HISTORICO COMPLETO DE MOVIMENTACOES");
            estacionamento.listarHistorico().forEach(Demo::print);

            titulo("FIM - todos os requisitos exercitados com sucesso");
        } finally {
            JPAUtil.close();
        }
    }

    private static void titulo(String t) {
        System.out.println();
        System.out.println("========================================================");
        System.out.println(" " + t);
        System.out.println("========================================================");
    }

    private static void print(Object o) {
        System.out.println("  " + o);
    }

    private static void tentar(Runnable r) {
        try {
            r.run();
            System.out.println("  [INESPERADO] nao falhou!");
        } catch (Exception e) {
            System.out.println("  OK - bloqueado: " + e.getMessage());
        }
    }
}
