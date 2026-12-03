package com.example.sigg_backend.db.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.sigg_backend.models.Parametrizacao;
import com.example.sigg_backend.db.util.Conexao;

// A tabela parametrizacao tem uma linha só (par_cod = 1): não há exclusão nem listagem.
// O gravar só é usado pelo model para recriar a linha com os valores padrão quando ela não existe
// (banco novo ou linha apagada direto no banco).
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
