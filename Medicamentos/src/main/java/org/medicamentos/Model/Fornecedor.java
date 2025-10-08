package org.medicamentos.Model;

import org.medicamentos.Util.ValidationUtils;

import java.util.Objects;

public class Fornecedor {
    private String cnpj;
    private String razaoSocial;
    private String telefone;
    private String email;
    private String cidade;
    private String estado;

    public Fornecedor(String cnpj, String razaoSocial, String telefone,
                      String email, String cidade, String estado) {
        ValidationUtils.validarCnpj(cnpj);
        ValidationUtils.validarStringNaoVazia(razaoSocial, "Razão Social");
        ValidationUtils.validarStringNaoVazia(telefone, "Telefone");
        ValidationUtils.validarStringNaoVazia(email, "Email");
        ValidationUtils.validarStringNaoVazia(cidade, "Cidade");
        ValidationUtils.validarStringNaoVazia(estado, "Estado");

        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.telefone = telefone;
        this.email = email;
        this.cidade = cidade;
        this.estado = estado;
    }
    public String getCnpj() {
        return cnpj;
    }
    public String getRazaoSocial() {
        return razaoSocial;
    }
    public String getTelefone() {
        return telefone;
    }
    public String getEmail() {
        return email;
    }
    public String getCidade() {
        return cidade;
    }
    public String getEstado() {
        return estado;
    }
    public void setCnpj(String cnpj) {
        ValidationUtils.validarCnpj(cnpj);
        this.cnpj = cnpj;
    }
    public void setRazaoSocial(String razaoSocial) {
        ValidationUtils.validarStringNaoVazia(razaoSocial, "Razão Social");
        this.razaoSocial = razaoSocial;
    }
    public void setTelefone(String telefone) {
        ValidationUtils.validarStringNaoVazia(telefone, "Telefone");
        this.telefone = telefone;
    }
    public void setEmail(String email) {
        ValidationUtils.validarStringNaoVazia(email, "Email");
        this.email = email;
    }
    public void setCidade(String cidade) {
        ValidationUtils.validarStringNaoVazia(cidade, "Cidade");
        this.cidade = cidade;
    }
    public void setEstado(String estado) {
        ValidationUtils.validarStringNaoVazia(estado, "Estado");
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", razaoSocial, cnpj);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Fornecedor)) return false;
        Fornecedor f = (Fornecedor) o;
        return Objects.equals(this.cnpj, f.cnpj);
    }
    @Override
    public int hashCode() {
        return Objects.hash(cnpj);
    }
}