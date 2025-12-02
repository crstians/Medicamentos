package com.example.medicamentos;

public class Medicamento {

    private String id;
    private String nome;
    private String descricao;
    private String horario;
    private String enderecoFarmacia;
    private boolean tomado;

    public Medicamento() {
    }

    public Medicamento(String id, String nome, String descricao, String horario, String enderecoFarmacia, boolean tomado) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.horario = horario;
        this.enderecoFarmacia = enderecoFarmacia;
        this.tomado = tomado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getEnderecoFarmacia() {
        return enderecoFarmacia;
    }

    public void setEnderecoFarmacia(String enderecoFarmacia) {
        this.enderecoFarmacia = enderecoFarmacia;
    }

    public boolean isTomado() {
        return tomado;
    }

    public void setTomado(boolean tomado) {
        this.tomado = tomado;
    }
}