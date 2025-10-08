package org.medicamentos.Service;

import org.medicamentos.Dao.MedicamentoDAO;
import org.medicamentos.Model.Medicamentos;
import org.medicamentos.Model.Fornecedor;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {

    private final MedicamentoDAO dao;

    public ReportService(MedicamentoDAO dao) {
        this.dao = dao;
    }

    public void inserir(Medicamentos m) throws IOException {
        if (dao.lerTodos().stream().anyMatch(x -> x.getCodigo().equals(m.getCodigo()))) {
            throw new IllegalArgumentException("Já existe medicamento com esse código: " + m.getCodigo());
        }
        dao.inserir(m);
    }

    public void excluir(String codigo) throws IOException {
        List<Medicamentos> lista = dao.lerTodos();
        boolean removed = lista.removeIf(m -> m.getCodigo().equals(codigo));
        if (!removed) throw new NoSuchElementException("Medicamento não encontrado: " + codigo);
        dao.salvarTodos(lista);
    }

    public Optional<Medicamentos> buscarPorCodigo(String codigo) throws IOException {
        return dao.lerTodos().stream()
                .filter(m -> m.getCodigo().equals(codigo))
                .findFirst();
    }

    public List<Medicamentos> listarTodos() throws IOException {
        return dao.lerTodos();
    }
    public List<Medicamentos> proximosAVencimento(int dias) throws IOException {
        return calcularProximosAVencimento(dao.lerTodos(), dias);
    }

    public List<Medicamentos> estoqueBaixo(int limite) throws IOException {
        return dao.lerTodos().stream()
                .filter(m -> m.getQuantidadeEstoque() < limite)
                .collect(Collectors.toList());
    }

    public Map<Fornecedor, BigDecimal> valorTotalPorFornecedor() throws IOException {
        return calcularValorTotalPorFornecedor(dao.lerTodos());
    }

    public Map<Boolean, List<Medicamentos>> medicamentosPorControlado() throws IOException {
        return calcularMedicamentosPorControlado(dao.lerTodos());
    }
    private List<Medicamentos> calcularProximosAVencimento(List<Medicamentos> lista, int dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return lista.stream()
                .filter(m -> !m.getDataValidade().isBefore(LocalDate.now()))
                .filter(m -> m.getDataValidade().isBefore(limite))
                .collect(Collectors.toList());
    }
    private Map<Fornecedor, BigDecimal> calcularValorTotalPorFornecedor(List<Medicamentos> lista) {
        return lista.stream()
                .collect(Collectors.groupingBy(
                        Medicamentos::getFornecedor,
                        Collectors.mapping(
                                m -> m.getPreco().multiply(BigDecimal.valueOf(m.getQuantidadeEstoque())),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));
    }
    private Map<Boolean, List<Medicamentos>> calcularMedicamentosPorControlado(List<Medicamentos> lista) {
        return lista.stream()
                .collect(Collectors.partitioningBy(Medicamentos::isControlado));
    }
    public Map<String, Object> gerarRelatorio() throws IOException {
        List<Medicamentos> todos = dao.lerTodos();
        Map<String, Object> relatorio = new HashMap<>();

        relatorio.put("totalEstoque", todos.stream().mapToInt(Medicamentos::getQuantidadeEstoque).sum());

        relatorio.put("valorPorFornecedor", calcularValorTotalPorFornecedor(todos));
        relatorio.put("proximosAVencimento", calcularProximosAVencimento(todos, 7));

        Map<Boolean, List<Medicamentos>> controlados = calcularMedicamentosPorControlado(todos);

        relatorio.put("controlados", controlados.getOrDefault(true, Collections.emptyList()).size());
        relatorio.put("naoControlados", controlados.getOrDefault(false, Collections.emptyList()).size());

        return relatorio;
    }
    public void inserirFornecedor(Fornecedor f) {
        System.out.println("Fornecedor cadastrado: " + f.getRazaoSocial());
    }
}