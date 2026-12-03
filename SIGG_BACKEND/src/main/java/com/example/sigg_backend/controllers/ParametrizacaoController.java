package com.example.sigg_backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sigg_backend.db.util.Conexao;
import com.example.sigg_backend.facade.AutorizacaoFacade;
import com.example.sigg_backend.facade.NaoEncontradoException;
import com.example.sigg_backend.facade.RegraNegocioException;
import com.example.sigg_backend.models.Parametrizacao;
import com.example.sigg_backend.models.UsuarioLogado;

// Camadas: controller → model (Parametrizacao) → DAO (ParametrizacaoDAO).
// GET é público (liberado na ConfiguracaoSeguranca: a tela de login já mostra nome e logo);
// PUT só para o administrador.
@CrossOrigin(origins = {"http://127.0.0.1:5500", "http://localhost:5173"})
@RestController
@RequestMapping("/parametrizacao")
public class ParametrizacaoController {

    private final Conexao conexao;
    private final AutorizacaoFacade autorizacao;

    public ParametrizacaoController(Conexao conexao, AutorizacaoFacade autorizacao) {
        this.conexao = conexao;
        this.autorizacao = autorizacao;
    }

    @GetMapping
    public ResponseEntity<Object> buscar() {
        Parametrizacao parametrizacao = new Parametrizacao().buscar(conexao);
        if (parametrizacao == null)
            throw new NaoEncontradoException("Não foi possível carregar a parametrização do sistema");
        return ResponseEntity.ok(parametrizacao);
    }

    @PutMapping
    public ResponseEntity<Object> alterar(@RequestBody Parametrizacao parametrizacao) {
        autorizacao.exigirPerfil(conexao, List.of(UsuarioLogado.ADMIN));
        if (parametrizacao == null)
            throw new RegraNegocioException("Os dados da parametrização são obrigatórios");
        parametrizacao.normalizar();
        String problema = parametrizacao.validar();
        if (problema != null)
            throw new RegraNegocioException(problema);
        if (!parametrizacao.alterar(conexao))
            throw new IllegalStateException("Não foi possível alterar a parametrização");
        return ResponseEntity.ok(parametrizacao);
    }
}
