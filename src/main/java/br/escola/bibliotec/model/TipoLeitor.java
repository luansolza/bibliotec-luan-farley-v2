package br.escola.bibliotec.model;

public enum TipoLeitor {

    ALUNO("Aluno"),
    PROFESSOR("Professor"),
    FUNCIONARIO("Funcionário");

    private final String descricao;

    TipoLeitor(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}