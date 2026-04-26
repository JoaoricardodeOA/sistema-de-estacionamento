package br.com.estacionamento;

import br.com.estacionamento.infra.JPAUtil;
import br.com.estacionamento.model.Estacionamento;
import br.com.estacionamento.model.Movimentacao;
import br.com.estacionamento.model.Vaga;
import br.com.estacionamento.model.Veiculo;
import br.com.estacionamento.service.VeiculoService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final int TOTAL_VAGAS_PADRAO = 10;
    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private final Scanner sc = new Scanner(System.in);
    private final VeiculoService veiculoService = new VeiculoService();
    private final Estacionamento estacionamento = new Estacionamento(TOTAL_VAGAS_PADRAO);

    public static void main(String[] args) {
        Main app = new Main();
        try {
            app.estacionamento.abrir();
            app.run();
        } finally {
            JPAUtil.close();
        }
    }

    private void run() {
        while (true) {
            mostrarMenu();
            String opcao = sc.nextLine().trim();
            try {
                switch (opcao) {
                    case "1" -> cadastrarVeiculo();
                    case "2" -> registrarEntrada();
                    case "3" -> registrarSaida();
                    case "4" -> listarEstacionados();
                    case "5" -> listarHistorico();
                    case "6" -> listarVagas();
                    case "7" -> listarVeiculos();
                    case "0" -> {
                        System.out.println("Encerrando...");
                        return;
                    }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (Exception e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("==== SISTEMA DE ESTACIONAMENTO ====");
        System.out.println("1 - Cadastrar veiculo");
        System.out.println("2 - Registrar entrada");
        System.out.println("3 - Registrar saida");
        System.out.println("4 - Veiculos estacionados agora");
        System.out.println("5 - Historico de movimentacoes");
        System.out.println("6 - Listar vagas");
        System.out.println("7 - Listar veiculos cadastrados");
        System.out.println("0 - Sair");
        System.out.print("Opcao: ");
    }

    private void cadastrarVeiculo() {
        System.out.print("Placa: ");
        String placa = sc.nextLine();
        System.out.print("Modelo: ");
        String modelo = sc.nextLine();
        System.out.print("Cor: ");
        String cor = sc.nextLine();
        System.out.print("Tipo (CARRO / MOTO / CAMINHONETE): ");
        String tipo = sc.nextLine();
        Veiculo v = veiculoService.cadastrar(placa, modelo, cor, tipo);
        System.out.println("Cadastrado: " + v);
    }

    private void registrarEntrada() {
        System.out.print("Placa do veiculo: ");
        String placa = sc.nextLine();
        LocalDateTime dataEntrada = lerDataHora("Data/hora de entrada");
        System.out.println("Vagas livres:");
        estacionamento.listarVagasLivres().forEach(va -> System.out.println("  - " + va));
        System.out.print("Numero da vaga: ");
        int numero = Integer.parseInt(sc.nextLine().trim());
        Movimentacao mov = estacionamento.registrarEntrada(placa, numero, dataEntrada);
        System.out.println("Entrada registrada: " + mov);
    }

    private void registrarSaida() {
        System.out.print("Placa do veiculo: ");
        String placa = sc.nextLine();
        LocalDateTime dataSaida = lerDataHora("Data/hora de saida");
        Movimentacao mov = estacionamento.registrarSaida(placa, dataSaida);
        System.out.println("Saida registrada.");
        System.out.println(mov);
        System.out.println("Valor a pagar: R$ " + mov.getValorPago());
    }

    private void listarEstacionados() {
        List<Movimentacao> lista = estacionamento.listarEstacionados();
        if (lista.isEmpty()) {
            System.out.println("Nenhum veiculo estacionado.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private void listarHistorico() {
        List<Movimentacao> lista = estacionamento.listarHistorico();
        if (lista.isEmpty()) {
            System.out.println("Sem historico.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private void listarVagas() {
        List<Vaga> vagas = estacionamento.listarVagas();
        if (vagas.isEmpty()) {
            System.out.println("Sem vagas cadastradas.");
            return;
        }
        vagas.forEach(System.out::println);
    }

    private void listarVeiculos() {
        List<Veiculo> veiculos = veiculoService.listarTodos();
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veiculo cadastrado.");
            return;
        }
        veiculos.forEach(System.out::println);
    }

    private LocalDateTime lerDataHora(String rotulo) {
        System.out.println(rotulo + " (deixe em branco para usar agora):");
        LocalDate data = lerData();
        if (data == null) {
            return LocalDateTime.now().withSecond(0).withNano(0);
        }
        LocalTime hora = lerHora();
        return LocalDateTime.of(data, hora);
    }

    private LocalDate lerData() {
        while (true) {
            System.out.print("  Data (dd/MM/aaaa) [ENTER = agora]: ");
            String linha = sc.nextLine().trim();
            if (linha.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(linha, FMT_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("  Data invalida. Exemplo: 24/04/2026");
            }
        }
    }

    private LocalTime lerHora() {
        while (true) {
            System.out.print("  Hora (HH:mm) [ENTER = agora]: ");
            String linha = sc.nextLine().trim();
            if (linha.isEmpty()) {
                return LocalTime.now().withSecond(0).withNano(0);
            }
            try {
                return LocalTime.parse(linha, FMT_HORA);
            } catch (DateTimeParseException e) {
                System.out.println("  Hora invalida. Exemplo: 14:30");
            }
        }
    }
}
