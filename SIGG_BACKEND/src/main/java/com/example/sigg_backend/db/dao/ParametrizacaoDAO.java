package com.example.sigg_backend.db.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.sigg_backend.models.Parametrizacao;
import com.example.sigg_backend.db.util.Conexao;

// A tabela parametrizacao tem uma linha só (par_cod = 1): não há exclusão nem listagem.
// O criarTabela e o gravar só são usados pelo model para recriar a tabela e a linha com os valores padrão
// quando elas não existem (banco novo, ou tabela/linha apagada direto no banco).
public class ParametrizacaoDAO {

    private static final int LINHA_UNICA = 1;

    public Parametrizacao get(Conexao conexao) {
        ResultSet rs = conexao.consultar(
                "SELECT par_sigla, par_nome_sistema, par_slogan, par_nome_grupo, par_endereco, par_cidade,"
                        + " par_estado, par_telefone, par_email, par_logo FROM parametrizacao WHERE par_cod = ?",
                LINHA_UNICA);
        try {
            if (rs != null && rs.next()) {
                Parametrizacao p = new Parametrizacao();
                p.setSigla(rs.getString("par_sigla"));
                p.setNomeSistema(rs.getString("par_nome_sistema"));
                p.setSlogan(rs.getString("par_slogan"));
                p.setNomeGrupo(rs.getString("par_nome_grupo"));
                p.setEndereco(rs.getString("par_endereco"));
                p.setCidade(rs.getString("par_cidade"));
                p.setEstado(rs.getString("par_estado"));
                p.setTelefone(rs.getString("par_telefone"));
                p.setEmail(rs.getString("par_email"));
                p.setLogo(rs.getString("par_logo"));
                return p;
            }
        } catch (SQLException sqlex) {
            return null;
        }
        return null;
    }

    // to_regclass devolve NULL quando a tabela não existe, sem dar erro (um SELECT direto na tabela apagada
    // daria erro e, dentro de uma transação, o Postgres recusaria os comandos seguintes, inclusive o CREATE).
    public boolean existeTabela(Conexao conexao) {
        ResultSet rs = conexao.consultar("SELECT to_regclass('parametrizacao') IS NOT NULL");
        try {
            return rs != null && rs.next() && rs.getBoolean(1);
        } catch (SQLException sqlex) {
            return false;
        }
    }

    // Mesma estrutura do Script_sql_v1.sql. IF NOT EXISTS: se a tabela já existe, não faz nada.
    public boolean criarTabela(Conexao conexao) {
        conexao.manipular(
                "CREATE TABLE IF NOT EXISTS parametrizacao ("
                        + " par_cod int4 NOT NULL CONSTRAINT parametrizacao_pk PRIMARY KEY"
                        + " CONSTRAINT parametrizacao_linha_unica_ck CHECK (par_cod = 1),"
                        + " par_sigla VARCHAR(20) NOT NULL,"
                        + " par_nome_sistema VARCHAR(80) NOT NULL,"
                        + " par_slogan VARCHAR(50),"
                        + " par_nome_grupo VARCHAR(80) NOT NULL,"
                        + " par_endereco VARCHAR(150),"
                        + " par_cidade VARCHAR(50),"
                        + " par_estado VARCHAR(2),"
                        + " par_telefone VARCHAR(11),"
                        + " par_email VARCHAR(60),"
                        + " par_logo TEXT)");
        return conexao.getMensagemErro().isEmpty();
    }

    // ON CONFLICT DO NOTHING: se outra requisição criou a linha no meio do caminho, fica a dela.
    public boolean gravar(Conexao conexao, Parametrizacao p) {
        conexao.manipular(
                "INSERT INTO parametrizacao (par_cod, par_sigla, par_nome_sistema, par_slogan, par_nome_grupo,"
                        + " par_endereco, par_cidade, par_estado, par_telefone, par_email, par_logo)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (par_cod) DO NOTHING",
                LINHA_UNICA, p.getSigla(), p.getNomeSistema(), p.getSlogan(), p.getNomeGrupo(), p.getEndereco(),
                p.getCidade(), p.getEstado(), p.getTelefone(), p.getEmail(), p.getLogo());
        return conexao.getMensagemErro().isEmpty();
    }

    public boolean alterar(Conexao conexao, Parametrizacao p) {
        return conexao.manipular(
                "UPDATE parametrizacao SET par_sigla = ?, par_nome_sistema = ?, par_slogan = ?, par_nome_grupo = ?,"
                        + " par_endereco = ?, par_cidade = ?, par_estado = ?, par_telefone = ?, par_email = ?,"
                        + " par_logo = ? WHERE par_cod = ?",
                p.getSigla(), p.getNomeSistema(), p.getSlogan(), p.getNomeGrupo(), p.getEndereco(), p.getCidade(),
                p.getEstado(), p.getTelefone(), p.getEmail(), p.getLogo(), LINHA_UNICA);
    }
}
