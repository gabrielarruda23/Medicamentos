package org.medicamentos.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.medicamentos.Dao.MedicamentoDAO;
import org.medicamentos.Model.Medicamentos;
import org.medicamentos.Model.Fornecedor;
import org.medicamentos.Service.ReportService;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MainController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNome;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtPrincipio;
    @FXML private DatePicker dpValidade;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtPreco;
    @FXML private CheckBox chkControlado;

    @FXML private TextField txtCnpj;
    @FXML private TextField txtRazao;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtCidade;
    @FXML private TextField txtEstado;

    @FXML private TableView<Medicamentos> tblMedicamentos;
    @FXML private TableColumn<Medicamentos, String> colCodigo;
    @FXML private TableColumn<Medicamentos, String> colNome;
    @FXML private TableColumn<Medicamentos, LocalDate> colValidade;
    @FXML private TableColumn<Medicamentos, Integer> colQtd;
    @FXML private TableColumn<Medicamentos, BigDecimal> colPreco;
    @FXML private TableColumn<Medicamentos, Boolean> colControlado;

    @FXML private TextArea txtResultadoBusca;
    @FXML private TextField txtBuscaCodigo;
    @FXML private TextArea txtRelatorios;

    private ReportService service;
    private ObservableList<Medicamentos> obsLista;

    @FXML
    public void initialize() {
        MedicamentoDAO dao = new MedicamentoDAO(Paths.get("medicamentos.csv"));
        service = new ReportService(dao);
        colCodigo.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("codigo"));
        colNome.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nome"));
        colValidade.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("dataValidade"));
        colQtd.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantidadeEstoque"));
        colPreco.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("preco"));
        colControlado.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("controlado"));

        obsLista = FXCollections.observableArrayList();
        tblMedicamentos.setItems(obsLista);

        listarTodosNaTabela();
    }

    private void listarTodosNaTabela() {
        obsLista.clear();
        try {
            obsLista.addAll(service.listarTodos());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao listar medicamentos: " + e.getMessage());
        }
    }
    @FXML
    private void onCadastrar() {
        try {
            Medicamentos m = criarMedicamentoDoFormulario();

            service.inserir(m);

            listarTodosNaTabela();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Medicamento cadastrado com sucesso!");
            limparFormulario();

        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao cadastrar", ex.getMessage());
        }
    }

    @FXML
    private void onRemoverSelecionado() {
        Medicamentos selecionado = tblMedicamentos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um medicamento para excluir.");
            return;
        }
        try {
            service.excluir(selecionado.getCodigo());
            listarTodosNaTabela();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Medicamento removido com sucesso!");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao remover", ex.getMessage());
        }
    }


    @FXML
    private void onBuscar() {
        String codigo = txtBuscaCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Digite um código para buscar.");
            return;
        }

        try {
            Optional<Medicamentos> opt = service.buscarPorCodigo(codigo);
            if (opt.isPresent()) {
                exibirMedicamentoNaBusca(opt.get());
            } else {
                txtResultadoBusca.setText("Medicamento com código " + codigo + " não encontrado.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro na busca", e.getMessage());
        }
    }
    @FXML
    private void onRelProximosVencer() {
        try {
            List<Medicamentos> lista = service.proximosAVencimento(30);
            StringBuilder sb = new StringBuilder("Medicamentos próximos a vencer (30 dias - Total: " + lista.size() + "):\n\n");
            for (Medicamentos m : lista) {
                sb.append(m.getCodigo()).append(" - ").append(m.getNome())
                        .append(" | Validade: ").append(m.getDataValidade()).append("\n");
            }
            txtRelatorios.setText(sb.toString());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gerar relatório: " + e.getMessage());
        }
    }

    @FXML
    private void onRelEstoqueBaixo() {
        try {
            int limite = 5;
            List<Medicamentos> lista = service.estoqueBaixo(limite);
            StringBuilder sb = new StringBuilder("Medicamentos com estoque baixo (Limite: " + limite + "):\n\n");
            for (Medicamentos m : lista) {
                sb.append(m.getCodigo()).append(" - ").append(m.getNome())
                        .append(" (Qtd: ").append(m.getQuantidadeEstoque()).append(")\n");
            }
            txtRelatorios.setText(sb.toString());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gerar relatório: " + e.getMessage());
        }
    }

    @FXML
    private void onRelValorPorFornecedor() {
        try {
            Map<Fornecedor, BigDecimal> mapa = service.valorTotalPorFornecedor();
            StringBuilder sb = new StringBuilder("Valor total de estoque por fornecedor:\n\n");

            mapa.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .forEach(entry ->
                            sb.append(entry.getKey().getRazaoSocial())
                                    .append(" = R$ ").append(entry.getValue().setScale(2, BigDecimal.ROUND_HALF_UP))
                                    .append("\n")
                    );
            txtRelatorios.setText(sb.toString());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gerar relatório: " + e.getMessage());
        }
    }

    @FXML
    private void onRelControlado() {
        try {
            Map<Boolean, List<Medicamentos>> mapa = service.medicamentosPorControlado();

            List<Medicamentos> controlados = mapa.getOrDefault(true, Collections.emptyList());
            List<Medicamentos> naoControlados = mapa.getOrDefault(false, Collections.emptyList());

            StringBuilder sb = new StringBuilder();

            sb.append("--- Medicamentos Controlados (Total: ").append(controlados.size()).append(") ---\n\n");
            for (Medicamentos m : controlados) {
                sb.append(m.getCodigo()).append(" - ").append(m.getNome()).append("\n");
            }

            sb.append("\n--- Medicamentos Não Controlados (Total: ").append(naoControlados.size()).append(") ---\n\n");
            for (Medicamentos m : naoControlados) {
                sb.append(m.getCodigo()).append(" - ").append(m.getNome()).append("\n");
            }

            txtRelatorios.setText(sb.toString());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gerar relatório: " + e.getMessage());
        }
    }
    @FXML
    private void onRelatorioGeral() {
        try {
            Map<String, Object> relatorio = service.gerarRelatorio();
            StringBuilder sb = new StringBuilder("--- RELATÓRIO GERAL DE ESTOQUE ---\n\n");

            sb.append("Total de Itens em Estoque: ").append(relatorio.get("totalEstoque")).append("\n");
            sb.append("Total de Controlados: ").append(relatorio.get("controlados")).append("\n");
            sb.append("Total de Não Controlados: ").append(relatorio.get("naoControlados")).append("\n\n");

            sb.append("--- Próximos a Vencer (7 dias) ---\n");
            List<Medicamentos> proximos = (List<Medicamentos>) relatorio.get("proximosAVencimento");
            if (proximos.isEmpty()) {
                sb.append("Nenhum medicamento próximo ao vencimento.\n\n");
            } else {
                proximos.forEach(m -> sb.append(m.getNome()).append(" (Validade: ").append(m.getDataValidade()).append(")\n"));
                sb.append("\n");
            }

            sb.append("--- Valor de Estoque por Fornecedor ---\n");
            Map<Fornecedor, BigDecimal> valorPorFornecedor = (Map<Fornecedor, BigDecimal>) relatorio.get("valorPorFornecedor");
            valorPorFornecedor.forEach((f, v) ->
                    sb.append(f.getRazaoSocial())
                            .append(" = R$ ").append(v.setScale(2, BigDecimal.ROUND_HALF_UP))
                            .append("\n")
            );

            txtRelatorios.setText(sb.toString());

        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao gerar relatório geral: " + e.getMessage());
        }
    }
    private Fornecedor criarFornecedorDoFormulario() {
        String cnpj = txtCnpj.getText().trim();
        String razao = txtRazao.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String email = txtEmail.getText().trim();
        String cidade = txtCidade.getText().trim();
        String estado = txtEstado.getText().trim();

        if (cnpj.isEmpty() || razao.isEmpty() || telefone.isEmpty() || email.isEmpty() || cidade.isEmpty() || estado.isEmpty()) {
            throw new IllegalArgumentException("Todos os campos do Fornecedor (CNPJ, Razão, Telefone, Email, Cidade, Estado) devem ser preenchidos!");
        }

        return new Fornecedor(cnpj, razao, telefone, email, cidade, estado);
    }
    private Medicamentos criarMedicamentoDoFormulario() {
        Fornecedor f = criarFornecedorDoFormulario();

        String codigo = txtCodigo.getText().trim();
        String nome = txtNome.getText().trim();
        String descricao = txtDescricao.getText().trim();
        String principio = txtPrincipio.getText().trim();
        LocalDate validade = dpValidade.getValue();
        boolean controlado = chkControlado.isSelected();

        if (codigo.isEmpty() || nome.isEmpty() || validade == null) {
            throw new IllegalArgumentException("Código, Nome e Data de Validade do Medicamento são obrigatórios!");
        }
        int qtd;
        BigDecimal preco;
        try {
            qtd = Integer.parseInt(txtQuantidade.getText().trim());
            preco = new BigDecimal(txtPreco.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantidade e Preço devem ser números válidos!");
        }

        return new Medicamentos(codigo, nome, descricao, principio, validade, qtd, preco, controlado, f);
    }

    private void exibirMedicamentoNaBusca(Medicamentos m) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- DADOS DO MEDICAMENTO ---\n");
        sb.append("Código: ").append(m.getCodigo()).append("\n");
        sb.append("Nome: ").append(m.getNome()).append("\n");
        sb.append("Descrição: ").append(m.getDescricao()).append("\n");
        sb.append("Princípio Ativo: ").append(m.getPrincipioAtivo()).append("\n");
        sb.append("Validade: ").append(m.getDataValidade()).append("\n");
        sb.append("Quantidade: ").append(m.getQuantidadeEstoque()).append("\n");
        sb.append("Preço: ").append(m.getPreco()).append("\n");
        sb.append("Controlado: ").append(m.isControlado() ? "Sim" : "Não").append("\n\n");

        sb.append("--- DADOS DO FORNECEDOR ---\n");
        sb.append("Razão Social: ").append(m.getFornecedor().getRazaoSocial()).append("\n");
        sb.append("CNPJ: ").append(m.getFornecedor().getCnpj()).append("\n");
        sb.append("Telefone: ").append(m.getFornecedor().getTelefone()).append("\n");
        sb.append("Email: ").append(m.getFornecedor().getEmail()).append("\n");
        sb.append("Cidade: ").append(m.getFornecedor().getCidade()).append("\n");
        sb.append("Estado: ").append(m.getFornecedor().getEstado()).append("\n");

        txtResultadoBusca.setText(sb.toString());
    }
    private void limparFormulario() {
        txtCodigo.clear();
        txtNome.clear();
        txtDescricao.clear();
        txtPrincipio.clear();
        dpValidade.setValue(null);
        txtQuantidade.clear();
        txtPreco.clear();
        chkControlado.setSelected(false);

        txtCnpj.clear();
        txtRazao.clear();
        txtTelefone.clear();
        txtEmail.clear();
        txtCidade.clear();
        txtEstado.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}