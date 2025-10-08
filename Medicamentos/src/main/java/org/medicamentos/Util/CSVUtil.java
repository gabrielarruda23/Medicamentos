package org.medicamentos.Util;

import org.medicamentos.Model.Fornecedor;
import org.medicamentos.Model.Medicamentos;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CSVUtil {
    private static final String SEPARATOR = ";";
    private static final DateTimeFormatter DF = DateTimeFormatter.ISO_LOCAL_DATE;

    public static List<Medicamentos> readFromFile(Path path) throws IOException {
        List<Medicamentos> lista = new ArrayList<>();
        if (!Files.exists(path)) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
            return lista;
        }
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(SEPARATOR, -1);
                if (parts.length < 14) continue;
                String codigo = parts[0];
                String nome = parts[1];
                String descricao = parts[2];
                String principioAtivo = parts[3];
                LocalDate dataValidade = LocalDate.parse(parts[4], DF);
                int quantidade = Integer.parseInt(parts[5]);
                BigDecimal preco = new BigDecimal(parts[6]);
                boolean controlado = Boolean.parseBoolean(parts[7]);

                Fornecedor f = new Fornecedor(parts[8], parts[9], parts[10], parts[11], parts[12], parts[13]);

                Medicamentos m = new Medicamentos(codigo, nome, descricao, principioAtivo, dataValidade,
                        quantidade, preco, controlado, f);
                lista.add(m);
            }
        }
        return lista;
    }

    public static void writeToFile(Path path, List<Medicamentos> lista) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE)) {
            for (Medicamentos m : lista) {
                StringBuilder sb = new StringBuilder();
                sb.append(m.getCodigo()).append(SEPARATOR)
                        .append(escape(m.getNome())).append(SEPARATOR)
                        .append(escape(m.getDescricao())).append(SEPARATOR)
                        .append(escape(m.getPrincipioAtivo())).append(SEPARATOR)
                        .append(m.getDataValidade().format(DF)).append(SEPARATOR)
                        .append(m.getQuantidadeEstoque()).append(SEPARATOR)
                        .append(m.getPreco()).append(SEPARATOR)
                        .append(m.isControlado()).append(SEPARATOR);

                Fornecedor f = m.getFornecedor();
                if (f != null) {
                    sb.append(escape(f.getCnpj())).append(SEPARATOR)
                            .append(escape(f.getRazaoSocial())).append(SEPARATOR)
                            .append(escape(f.getTelefone())).append(SEPARATOR)
                            .append(escape(f.getEmail())).append(SEPARATOR)
                            .append(escape(f.getCidade())).append(SEPARATOR)
                            .append(escape(f.getEstado()));
                } else {
                    sb.append(";;;;;");
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace(SEPARATOR, " ");
    }
}
