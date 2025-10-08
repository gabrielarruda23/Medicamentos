package org.medicamentos.Dao;

import org.medicamentos.Model.Medicamentos;
import org.medicamentos.Model.Fornecedor;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.*;

public class MedicamentoDAO {

    private final Path arquivo;

    public MedicamentoDAO(Path arquivo) {
        this.arquivo = arquivo;
    }

    public List<Medicamentos> lerTodos() throws IOException {
        List<Medicamentos> lista = new ArrayList<>();

        if (!Files.exists(arquivo)) {
            try (BufferedWriter bw = Files.newBufferedWriter(arquivo)) {
                bw.write(getCabecalho());
                bw.newLine();
            }
            return lista;
        }

        try (BufferedReader br = Files.newBufferedReader(arquivo)) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank()) continue;

                try {
                    String[] partes = linha.split(";", -1);

                    if (partes.length < 14) {
                        System.err.println("Aviso: Linha malformada ignorada (menos de 14 colunas): " + linha);
                        continue;
                    }

                    String codigo = partes[0];
                    String nome = partes[1];
                    String descricao = partes[2];
                    String principioAtivo = partes[3];
                    LocalDate dataValidade = LocalDate.parse(partes[4]);

                    int quantidadeEstoque = partes[5].isEmpty() ? 0 : Integer.parseInt(partes[5]);

                    BigDecimal preco = new BigDecimal(partes[6]);
                    boolean controlado = Boolean.parseBoolean(partes[7]);
                    String cnpj = partes[8];
                    String razao = partes[9];
                    String telefone = partes[10];
                    String email = partes[11];
                    String cidade = partes[12];
                    String estado = partes[13];

                    Fornecedor f = new Fornecedor(cnpj, razao, telefone, email, cidade, estado);
                    Medicamentos m = new Medicamentos(codigo, nome, descricao, principioAtivo, dataValidade, quantidadeEstoque, preco, controlado, f);
                    lista.add(m);

                } catch (Exception e) {
                    System.err.println("Erro ao processar a linha (ignorado): " + linha + ". Detalhes: " + e.getMessage());
                }
            }
        }

        return lista;
    }

    public void salvarTodos(List<Medicamentos> lista) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(arquivo, StandardOpenOption.TRUNCATE_EXISTING)) {
            bw.write(getCabecalho());
            bw.newLine();
            for (Medicamentos m : lista) {
                bw.write(toLinhaCsv(m));
                bw.newLine();
            }
        }
    }

    public void inserir(Medicamentos m) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(arquivo, StandardOpenOption.APPEND)) {
            bw.write(toLinhaCsv(m));
            bw.newLine();
        }
    }

    public void excluir(String codigo) throws IOException, NoSuchElementException {
        List<Medicamentos> lista = lerTodos();
        boolean removido = lista.removeIf(m -> m.getCodigo().equals(codigo));
        if (removido) {
            salvarTodos(lista);
        } else {
            throw new NoSuchElementException("Medicamento com código " + codigo + " não encontrado.");
        }
    }

    public Optional<Medicamentos> buscarPorCodigo(String codigo) throws IOException {
        return lerTodos().stream()
                .filter(m -> m.getCodigo().equals(codigo))
                .findFirst();
    }

    private String getCabecalho() {
        return "codigo;nome;descricao;principioAtivo;dataValidade;" +
                "quantidadeEstoque;preco;controlado;" +
                "fornecedor_cnpj;fornecedor_razaoSocial;fornecedor_telefone;" +
                "fornecedor_email;fornecedor_cidade;fornecedor_estado";
    }

    private String toLinhaCsv(Medicamentos m) {
        StringBuilder sb = new StringBuilder();
        sb.append(m.getCodigo()).append(";");
        sb.append(m.getNome()).append(";");
        sb.append(m.getDescricao()).append(";");
        sb.append(m.getPrincipioAtivo()).append(";");
        sb.append(m.getDataValidade().toString()).append(";");
        sb.append(m.getQuantidadeEstoque()).append(";");
        sb.append(m.getPreco().toPlainString()).append(";");
        sb.append(m.isControlado()).append(";");
        Fornecedor f = m.getFornecedor();
        sb.append(f.getCnpj()).append(";");
        sb.append(f.getRazaoSocial()).append(";");
        sb.append(f.getTelefone()).append(";");
        sb.append(f.getEmail()).append(";");
        sb.append(f.getCidade()).append(";");
        sb.append(f.getEstado());
        return sb.toString();
    }
}