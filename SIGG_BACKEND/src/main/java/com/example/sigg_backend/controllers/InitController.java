package com.example.sigg_backend.controllers;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.sigg_backend.db.util.Conexao;
import com.example.sigg_backend.db.util.SingletonDB;
import com.example.sigg_backend.models.Parametrizacao;

// Roda uma única vez, na subida da aplicação: pede a conexão ao SingletonDB e a entrega ao Spring,
// que injeta essa mesma instância no construtor de todos os controllers.
// O DataSource (pool de conexões) é o do próprio Spring, montado a partir do application.properties.
@Configuration
public class InitController {

    private static final Logger log = LoggerFactory.getLogger(InitController.class);

    @Bean
    public Conexao conexao(DataSource dataSource) {
        return SingletonDB.getConexao(dataSource);
    }

    // Na subida, confere se a parametrização existe; se for a primeira vez (banco sem a tabela ou sem a linha),
    // cria a tabela e grava a padrão.
    // Se o banco não responder, só avisa no log: o GET /parametrizacao tenta de novo a cada chamada.
    @Bean
    public ApplicationRunner parametrizacaoPadrao(Conexao conexao) {
        return argumentos -> {
            try {
                if (new Parametrizacao().buscar(conexao) == null)
                    log.warn("Parametrização não carregada: {}", conexao.getMensagemErro());
            } catch (RuntimeException ex) {
                log.warn("Parametrização não carregada: {}", ex.getMessage());
            }
        };
    }
}
