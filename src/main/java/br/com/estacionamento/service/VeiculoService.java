package br.com.estacionamento.service;

import br.com.estacionamento.infra.JPAUtil;
import br.com.estacionamento.model.Caminhonete;
import br.com.estacionamento.model.Carro;
import br.com.estacionamento.model.Moto;
import br.com.estacionamento.model.Veiculo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;

public class VeiculoService {

    public Veiculo cadastrar(String placa, String modelo, String cor, String tipo) {
        placa = placa.trim().toUpperCase();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            if (existePlaca(em, placa)) {
                throw new IllegalStateException("Ja existe um veiculo cadastrado com a placa " + placa);
            }
            Veiculo veiculo = criarPorTipo(tipo, placa, modelo.trim(), cor.trim());
            em.getTransaction().begin();
            em.persist(veiculo);
            em.getTransaction().commit();
            return veiculo;
        } finally {
            em.close();
        }
    }

    public List<Veiculo> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT v FROM Veiculo v ORDER BY v.placa", Veiculo.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Veiculo buscarPorPlaca(String placa) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT v FROM Veiculo v WHERE v.placa = :p", Veiculo.class)
                    .setParameter("p", placa.trim().toUpperCase())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    private boolean existePlaca(EntityManager em, String placa) {
        Long total = em.createQuery(
                        "SELECT COUNT(v) FROM Veiculo v WHERE v.placa = :p", Long.class)
                .setParameter("p", placa)
                .getSingleResult();
        return total > 0;
    }

    private Veiculo criarPorTipo(String tipo, String placa, String modelo, String cor) {
        return switch (tipo.trim().toUpperCase()) {
            case "CARRO" -> new Carro(placa, modelo, cor);
            case "MOTO" -> new Moto(placa, modelo, cor);
            case "CAMINHONETE" -> new Caminhonete(placa, modelo, cor);
            default -> throw new IllegalArgumentException(
                    "Tipo invalido: use CARRO, MOTO ou CAMINHONETE");
        };
    }
}
