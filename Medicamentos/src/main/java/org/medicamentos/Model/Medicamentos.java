package org.medicamentos.Model;

import org.medicamentos.Util.ValidationUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Medicamentos {
    private final String codigo;
    private String nome;
    private String descricao;
    private String principioAtivo;
    private LocalDate dataValidade;
    private int quantidadeEstoque;
    private BigDecimal preco;
    private boolean controlado;
    private Fornecedor fornecedor;

    public Medicamentos(String codigo, String nome, String descricao,
                        String principioAtivo, LocalDate dataValidade,
                        int quantidadeEstoque, BigDecimal preco,
                        boolean controlado, Fornecedor fornecedor) {

        ValidationUtils.validarCodigo(codigo);
        ValidationUtils.validarNome(nome);
        ValidationUtils.validarStringNaoVazia(principioAtivo, "Princípio Ativo");
        ValidationUtils.validarDataValidade(dataValidade);
        ValidationUtils.validarQuantidade(quantidadeEstoque);
        ValidationUtils.validarPreco(preco);
        ValidationUtils.validarObjetoNaoNulo(fornecedor, "Fornecedor");

        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.principioAtivo = principioAtivo;
        this.dataValidade = dataValidade;
        this.quantidadeEstoque = quantidadeEstoque;
        this.preco = preco;
        this.controlado = controlado;
        this.fornecedor = fornecedor;
    }

    public String getCodigo() {
        return codigo;
    }
    public String getNome() {
        return nome;
    }
    public String getDescricao() {
        return descricao;
    }
    public String getPrincipioAtivo() {
        return principioAtivo;
    }
    public LocalDate getDataValidade() {
        return dataValidade;
    }
    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }
    public BigDecimal getPreco() {
        return preco;
    }
    public boolean isControlado() {
        return controlado;
    }
    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setNome(String nome) {
        ValidationUtils.validarNome(nome);
        this.nome = nome;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public void setPrincipioAtivo(String principioAtivo) {
        ValidationUtils.validarStringNaoVazia(principioAtivo, "Princípio Ativo");
        this.principioAtivo = principioAtivo;
    }
    public void setDataValidade(LocalDate dataValidade) {
        ValidationUtils.validarDataValidade(dataValidade);
        this.dataValidade = dataValidade;
    }
    public void setQuantidadeEstoque(int quantidadeEstoque) {
        ValidationUtils.validarQuantidade(quantidadeEstoque);
        this.quantidadeEstoque = quantidadeEstoque;
    }
    public void setPreco(BigDecimal preco) {
        ValidationUtils.validarPreco(preco);
        this.preco = preco;
    }
    public void setControlado(boolean controlado) {
        this.controlado = controlado;
    }
    public void setFornecedor(Fornecedor fornecedor) {
        ValidationUtils.validarObjetoNaoNulo(fornecedor, "Fornecedor");
        this.fornecedor = fornecedor;
    }

    @Override
    public String toString() {
        return String.format("%s – %s (estoque: %d)", codigo, nome, quantidadeEstoque);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medicamentos)) return false;
        Medicamentos m = (Medicamentos) o;
        return Objects.equals(this.codigo, m.codigo);
    }
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}