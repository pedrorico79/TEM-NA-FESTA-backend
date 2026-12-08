package com.temnafesta.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.cache.CacheStatistics;
import org.springframework.data.redis.cache.CacheStatisticsCollector;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.lang.Nullable;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

final class RedisCacheWriterComFallback implements RedisCacheWriter {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheWriterComFallback.class);

    private final RedisCacheWriter writer;

    RedisCacheWriterComFallback(RedisCacheWriter writer) {
        this.writer = writer;
    }

    @Override
    @Nullable
    public byte[] get(String nome, byte[] chave) {
        return get(nome, chave, null);
    }

    @Override
    @Nullable
    public byte[] get(String nome, byte[] chave, @Nullable Duration ttl) {
        try {
            return writer.get(nome, chave, ttl);
        } catch (RedisConnectionFailureException | QueryTimeoutException erro) {
            registrarFalha("ler o cache", nome, erro);
            return null;
        }
    }

    @Override
    public void put(String nome, byte[] chave, byte[] valor, @Nullable Duration ttl) {
        try {
            writer.put(nome, chave, valor, ttl);
        } catch (RedisConnectionFailureException | QueryTimeoutException erro) {
            registrarFalha("gravar no cache", nome, erro);
        }
    }

    @Override
    public void remove(String nome, byte[] chave) {
        try {
            writer.remove(nome, chave);
        } catch (RedisConnectionFailureException | QueryTimeoutException erro) {
            registrarFalha("remover uma entrada do cache", nome, erro);
        }
    }

    @Override
    public void clean(String nome, byte[] padrao) {
        try {
            writer.clean(nome, padrao);
        } catch (RedisConnectionFailureException | QueryTimeoutException erro) {
            registrarFalha("invalidar o cache", nome, erro);
        }
    }

    @Override
    public boolean supportsAsyncRetrieve() {
        return writer.supportsAsyncRetrieve();
    }

    @Override
    public CompletableFuture<byte[]> retrieve(String nome, byte[] chave, @Nullable Duration ttl) {
        return writer.retrieve(nome, chave, ttl);
    }

    @Override
    public CompletableFuture<Void> store(String nome, byte[] chave, byte[] valor, @Nullable Duration ttl) {
        return writer.store(nome, chave, valor, ttl);
    }

    @Override
    @Nullable
    public byte[] putIfAbsent(String nome, byte[] chave, byte[] valor, @Nullable Duration ttl) {
        return writer.putIfAbsent(nome, chave, valor, ttl);
    }

    @Override
    public CacheStatistics getCacheStatistics(String nome) {
        return writer.getCacheStatistics(nome);
    }

    @Override
    public void clearStatistics(String nome) {
        writer.clearStatistics(nome);
    }

    @Override
    public RedisCacheWriter withStatisticsCollector(CacheStatisticsCollector coletor) {
        return new RedisCacheWriterComFallback(writer.withStatisticsCollector(coletor));
    }

    private void registrarFalha(String operacao, String nome, RuntimeException erro) {
        log.warn("Redis indisponível ao {} '{}': {}", operacao, nome, erro.getMessage());
    }
}
