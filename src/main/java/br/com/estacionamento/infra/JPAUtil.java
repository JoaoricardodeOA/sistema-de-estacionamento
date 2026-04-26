package br.com.estacionamento.infra;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class JPAUtil {

    private static final EntityManagerFactory EMF = build();

    private JPAUtil() {}

    private static EntityManagerFactory build() {
        Map<String, String> overrides = new HashMap<>();
        addIfPresent(overrides, "jakarta.persistence.jdbc.user", "PG_USER");
        addIfPresent(overrides, "jakarta.persistence.jdbc.password", "PG_PASSWORD");
        addIfPresent(overrides, "jakarta.persistence.jdbc.url", "PG_URL");
        return Persistence.createEntityManagerFactory("estacionamentoPU", overrides);
    }

    private static void addIfPresent(Map<String, String> map, String jpaKey, String envKey) {
        String value = System.getProperty(jpaKey);
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }
        if (value != null && !value.isBlank()) {
            map.put(jpaKey, value);
        }
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void close() {
        if (EMF.isOpen()) {
            EMF.close();
        }
    }
}
