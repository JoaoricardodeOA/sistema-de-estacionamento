package br.com.estacionamento.model;

import br.com.estacionamento.infra.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Representa o proprio estacionamento: contem as vagas e orquestra as
 * operacoes de entrada e saida de veiculos, alem de oferecer as
 * listagens (estacionados agora, historico).
 */
public class Estacionamento {

    private final int totalVagas;

    public Estacionamento(int totalVagas) {
        this.totalVagas = totalVagas;
    }

    public Estacionamento() {
        this(10);
    }

    public void abrir() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long existentes = em.createQuery(
                            "SELECT COUNT(v) FROM Vaga v", Long.class)
                    .getSingleResult();
            if (existentes > 0) {
                return;
            }
            em.getTransaction().begin();
            for (int i = 1; i <= totalVagas; i++) {
                em.persist(new Vaga(i));
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Vaga> listarVagas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM Vaga v ORDER BY v.numero", Vaga.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Vaga> listarVagasLivres() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM Vaga v WHERE v.ocupada = false ORDER BY v.numero",
                            Vaga.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Movimentacao registrarEntrada(String placa, int numeroVaga, LocalDateTime dataEntrada) {
        if (dataEntrada == null) {
            throw new IllegalArgumentException("Data de entrada e obrigatoria.");
        }
        placa = placa.trim().toUpperCase();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Veiculo veiculo = buscarVeiculoPorPlaca(em, placa);
            if (veiculo == null) {
                throw new IllegalStateException(
                        "Veiculo com placa " + placa + " nao esta cadastrado.");
            }
            if (veiculoJaEstacionado(em, veiculo.getId())) {
                throw new IllegalStateException(
                        "O veiculo " + placa + " ja esta estacionado.");
            }
            Vaga vaga = buscarVagaPorNumero(em, numeroVaga);
            if (vaga == null) {
                throw new IllegalStateException("Vaga " + numeroVaga + " nao existe.");
            }
            if (vaga.isOcupada()) {
                throw new IllegalStateException("Vaga " + numeroVaga + " ja esta ocupada.");
            }

            vaga.ocupar();
            em.merge(vaga);
            Movimentacao mov = new Movimentacao(veiculo, vaga, dataEntrada);
            em.persist(mov);
            em.getTransaction().commit();
            return mov;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Movimentacao registrarSaida(String placa, LocalDateTime dataSaida) {
        if (dataSaida == null) {
            throw new IllegalArgumentException("Data de saida e obrigatoria.");
        }
        placa = placa.trim().toUpperCase();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Veiculo veiculo = buscarVeiculoPorPlaca(em, placa);
            if (veiculo == null) {
                throw new IllegalStateException(
                        "Veiculo com placa " + placa + " nao esta cadastrado.");
            }
            Movimentacao mov = movimentacaoAberta(em, veiculo.getId());
            if (mov == null) {
                throw new IllegalStateException(
                        "O veiculo " + placa + " nao esta estacionado (sem entrada aberta).");
            }
            if (dataSaida.isBefore(mov.getDataEntrada())) {
                throw new IllegalStateException(
                        "Data de saida nao pode ser anterior a data de entrada (" +
                                mov.getDataEntrada() + ").");
            }

            mov.registrarSaida(dataSaida);
            Vaga vaga = mov.getVaga();
            vaga.liberar();
            em.merge(vaga);
            em.getTransaction().commit();
            return mov;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Movimentacao> listarEstacionados() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Movimentacao m WHERE m.dataSaida IS NULL " +
                                    "ORDER BY m.dataEntrada", Movimentacao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Movimentacao> listarHistorico() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Movimentacao m ORDER BY m.dataEntrada DESC",
                            Movimentacao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    private Veiculo buscarVeiculoPorPlaca(EntityManager em, String placa) {
        try {
            return em.createQuery(
                            "SELECT v FROM Veiculo v WHERE v.placa = :p", Veiculo.class)
                    .setParameter("p", placa)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    private Vaga buscarVagaPorNumero(EntityManager em, int numero) {
        try {
            return em.createQuery(
                            "SELECT v FROM Vaga v WHERE v.numero = :n", Vaga.class)
                    .setParameter("n", numero)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    private boolean veiculoJaEstacionado(EntityManager em, Long veiculoId) {
        Long total = em.createQuery(
                        "SELECT COUNT(m) FROM Movimentacao m " +
                                "WHERE m.veiculo.id = :id AND m.dataSaida IS NULL",
                        Long.class)
                .setParameter("id", veiculoId)
                .getSingleResult();
        return total > 0;
    }

    private Movimentacao movimentacaoAberta(EntityManager em, Long veiculoId) {
        try {
            return em.createQuery(
                            "SELECT m FROM Movimentacao m " +
                                    "WHERE m.veiculo.id = :id AND m.dataSaida IS NULL",
                            Movimentacao.class)
                    .setParameter("id", veiculoId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
