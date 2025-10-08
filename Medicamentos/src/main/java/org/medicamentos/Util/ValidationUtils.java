package org.medicamentos.Util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern CODIGO_PATTERN = Pattern.compile("^[A-Za-z0-9]{7}$");
    private static final Pattern CNPJ_PATTERN = Pattern.compile("\\d{14}");

    public static void validarStringNaoVazia(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " não pode ser nulo ou vazio.");
        }
    }
    public static void validarObjetoNaoNulo(Object objeto, String nomeCampo) {
        if (objeto == null) {
            throw new IllegalArgumentException(nomeCampo + " não pode ser nulo.");
        }
    }
    public static void validarCodigo(String codigo) {
        if (codigo == null || !CODIGO_PATTERN.matcher(codigo).matches()) {
            throw new IllegalArgumentException("Código inválido: deve ter 7 caracteres alfanuméricos");
        }
    }

    public static void validarNome(String nome) {
        validarStringNaoVazia(nome, "Nome");

        if (nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome inválido: mínimo 3 caracteres");
        }
    }

    public static void validarDataValidade(LocalDate dataValidade) {
        if (dataValidade == null) {
            throw new IllegalArgumentException("Data de validade não pode ser nula");
        }
        if (dataValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Data de validade já expirou");
        }
    }

    public static void validarQuantidade(int qtd) {
        if (qtd < 0) {
            throw new IllegalArgumentException("Quantidade em estoque não pode ser negativa");
        }
    }

    public static void validarPreco(BigDecimal preco) {
        if (preco == null) {
            throw new IllegalArgumentException("Preço não pode ser nulo");
        }
        if (preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero");
        }
    }

    public static void validarCnpj(String cnpj) {
        validarStringNaoVazia(cnpj, "CNPJ");

        String apenasDigitos = cnpj.replaceAll("\\D", "");

        if (!CNPJ_PATTERN.matcher(apenasDigitos).matches()) {
            throw new IllegalArgumentException("CNPJ deve ter exatamente 14 dígitos");
        }
    }
}