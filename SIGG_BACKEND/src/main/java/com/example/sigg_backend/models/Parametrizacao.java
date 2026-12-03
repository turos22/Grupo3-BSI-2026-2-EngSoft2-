package com.example.sigg_backend.models;

import com.example.sigg_backend.db.dao.ParametrizacaoDAO;
import com.example.sigg_backend.db.util.Conexao;

// Parametrização do sistema: nome, logo e informações do grupo, guardados no banco (tabela parametrizacao,
// linha única) para que possam ser trocados sem mexer no código.
// Se a tabela ou a linha não existirem (primeira subida com banco novo, ou apagadas direto no banco),
// o buscar recria a tabela e grava a linha com os valores padrão abaixo, os mesmos do Script_sql_v1.sql.
public class Parametrizacao {

    // Logo como data URL. ~700 mil caracteres em base64 ≈ 500 KB de imagem.
    public static final int TAMANHO_MAXIMO_LOGO = 700_000;
    private static final String PREFIXO_LOGO = "^data:image/(png|jpeg|webp|gif);base64,[A-Za-z0-9+/=]+$";

    private String sigla;
    private String nomeSistema;
    private String slogan;
    private String nomeGrupo;
    private String endereco;
    private String cidade;
    private String estado;
    private String telefone;
    private String email;
    private String logo;

    public Parametrizacao() {
    }

    public static Parametrizacao padrao() {
        Parametrizacao p = new Parametrizacao();
        p.sigla = "SIGG";
        p.nomeSistema = "Sistema Integrado de Gestão Guayporé";
        p.slogan = "Sempre Alerta";
        p.nomeGrupo = "Grupo de Escoteiros Guayporé 186º/SP";
        p.endereco = "Cidade da Criança - Casa do Escoteiro, Rodovia Raposo Tavares, S/N, Km 561,5";
        p.cidade = "Presidente Prudente";
        p.estado = "SP";
        p.telefone = "1839162262";
        p.email = "contato@grupoescoteiroguaypore.com.br";
        p.logo = null;
        return p;
    }

    // Deixa os textos sem espaços nas pontas e troca texto vazio por null nos campos opcionais.
    public void normalizar() {
        sigla = aparar(sigla);
        nomeSistema = aparar(nomeSistema);
        slogan = aparar(slogan);
        nomeGrupo = aparar(nomeGrupo);
        endereco = aparar(endereco);
        cidade = aparar(cidade);
        estado = estado == null ? null : aparar(estado.toUpperCase());
        telefone = telefone == null ? null : aparar(telefone.replaceAll("\\D", ""));
        email = aparar(email);
        logo = aparar(logo);
    }

    // Devolve o problema encontrado, ou null se estiver tudo certo. Chame normalizar() antes.
    public String validar() {
        if (sigla == null || sigla.length() > 20)
            return "A sigla do sistema é obrigatória (até 20 caracteres)";
        if (nomeSistema == null || nomeSistema.length() > 80)
            return "O nome do sistema é obrigatório (até 80 caracteres)";
        if (nomeGrupo == null || nomeGrupo.length() > 80)
            return "O nome do grupo é obrigatório (até 80 caracteres)";
        if (slogan != null && slogan.length() > 50)
            return "O slogan deve ter até 50 caracteres";
        if (endereco != null && endereco.length() > 150)
            return "O endereço deve ter até 150 caracteres";
        if (cidade != null && cidade.length() > 50)
            return "A cidade deve ter até 50 caracteres";
        if (estado != null && !Uf.valida(estado))
            return "O estado deve ser a sigla de uma UF válida (ex.: SP)";
        if (telefone != null && !telefone.matches("\\d{10,11}"))
            return "O telefone deve ter DDD + número (10 ou 11 dígitos)";
        if (email != null && (email.length() > 60 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")))
            return "E-mail inválido (até 60 caracteres)";
        if (logo != null) {
            if (logo.length() > TAMANHO_MAXIMO_LOGO)
                return "O logo é grande demais (máximo de 500 KB)";
            if (!logo.matches(PREFIXO_LOGO))
                return "O logo deve ser uma imagem PNG, JPG, WEBP ou GIF";
        }
        return null;
    }

    // Devolve a parametrização do banco; se a tabela não existir, cria; se a linha não existir, grava a padrão
    // e devolve ela. null só se o banco não responder.
    public Parametrizacao buscar(Conexao conexao) {
        ParametrizacaoDAO dao = new ParametrizacaoDAO();
        if (!dao.existeTabela(conexao) && !dao.criarTabela(conexao))
            return null;
        Parametrizacao atual = dao.get(conexao);
        if (atual == null && dao.gravar(conexao, padrao()))
            atual = dao.get(conexao);
        return atual;
    }

    // Garante que a linha existe antes do UPDATE (senão ele não alteraria nada).
    public boolean alterar(Conexao conexao) {
        if (buscar(conexao) == null)
            return false;
        return new ParametrizacaoDAO().alterar(conexao, this);
    }

    private static String aparar(String texto) {
        if (texto == null)
            return null;
        String aparado = texto.trim();
        return aparado.isEmpty() ? null : aparado;
    }

    public String getSigla() {
        return sigla;
    }

    public void setSigla(String sigla) {
        this.sigla = sigla;
    }

    public String getNomeSistema() {
        return nomeSistema;
    }

    public void setNomeSistema(String nomeSistema) {
        this.nomeSistema = nomeSistema;
    }

    public String getSlogan() {
        return slogan;
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan;
    }

    public String getNomeGrupo() {
        return nomeGrupo;
    }

    public void setNomeGrupo(String nomeGrupo) {
        this.nomeGrupo = nomeGrupo;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }
}
