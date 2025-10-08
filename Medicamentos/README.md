O "Sistema de Gestão de Medicamentos" JavaFX Descrição do Projeto O sistema tem como objetivo gerenciar o estoque de medicamentos de uma farmácia, permitindo o cadastro, exclusão, consulta e listagem de medicamentos. Os dados são persistidos em um arquivo CSV e manipulados utilizando JavaFX para a interface e Java Stream API para geração de relatórios.

*Tecnologias Utilizadas:*
- Java 17+

- JavaFX 17+ 

- Maven 

- SceneBuilder 

- CSV (persistência em arquivo texto) 

- Stream API (Java 8+)

*Estrutura do Projeto:* org.medicamentos/ Controller/ MainController.java/ Dao/ MedicamentoDAO.java/ Model/ Medicamentos.java/ Fornecedor.java/ Service/ ReportService.java/ View/ Main.java/ Main-view.fxml

*Explicação das Classes:* 
- Fornecedor.java (pacote: model) Classe que representa os dados do fornecedor do medicamento. Atributos: cnpj - String, validado conforme formato padrão. razaoSocial - Nome da empresa. telefone, email, cidade, estado.
- Medicamentos.java (pacote: model) Classe que representa o medicamento cadastrado. Atributos: codigo - String (7 caracteres alfanuméricos, como “MED0001”). nome, descricao, principioAtivo - informações básicas. dataValidade - LocalDate, não pode ser passada. quantidadeEstoque - inteiro, não negativo. preco - BigDecimal, positivo. controlado - booleano (se o medicamento é controlado). fornecedor - objeto Fornecedor associado.
- MedicamentoDAO.java (pacote: dao) Responsável por salvar, carregar, atualizar e remover medicamentos do arquivo CSV. Principais métodos: listarTodos() inserir(Medicamentos m) remover(String codigo) buscarPorCodigo(String codigo) Cada linha do CSV contém todos os dados do medicamento e seu fornecedor, separados por ;.
- ReportService.java (pacote: service) Classe responsável pelos relatórios com Stream API. Exemplos implementados: filtrarProximosVencimentos() - lista medicamentos com validade nos próximos 30 dias. filtrarEstoqueBaixo() - lista medicamentos com menos de 5 unidades. calcularValorTotalPorFornecedor() - soma o valor total em estoque por fornecedor. listarControlados() - separa medicamentos controlados e não controlados.
- MainController.java (pacote: controller) Controlador principal da interface JavaFX. Gerencia os eventos dos botões e campos: Cadastrar Medicamento Excluir Medicamento Selecionado Listar Todos Gerar Relatórios
- Faz a ponte entre a interface (FXML) e as classes de lógica (DAO e Service).
- Main.java (pacote: view) Classe que inicializa o JavaFX e carrega a interface gráfica (Main-view.fxml).
- Main-view.fxml (pacote: view) Arquivo de layout criado no SceneBuilder. Contém as abas: Cadastro - formulário para inserir medicamento e fornecedor. Listagem - tabela (TableView) com todos os medicamentos. Busca - pesquisa por código. Relatórios - exibe resultados gerados pela Stream API.

Persistência de Dados (CSV) O arquivo CSV é gerado automaticamente no diretório do projeto, com campos separados por ;. 

Exemplo de linha:
- "MED0001;Paracetamol;Analgésico;Paracetamol;2026-10-31;100;8.00;false;12.345.678/0001-90;Farmácia Alfa;(11)1234-5678;alfa@fornecedor.com;São Paulo;SP" 

Cada vez que o usuário adiciona, remove ou atualiza um medicamento, o arquivo é reescrito para manter a consistência.


Relatórios Implementados Relatório Descrição Método Medicamentos próximos ao vencimento Mostra os que vencem em até 30 dias filtrarProximosVencimentos() Estoque baixo Medicamentos com menos de 5 unidades filtrarEstoqueBaixo() Valor total do estoque por fornecedor Usa reduce para somar os valores calcularValorTotalPorFornecedor() Controlados vs. não controlados Filtra e separa por tipo listarControlados().

*Validação e Tratamento de Erros Código:*
- deve ter 7 caracteres (ex: MED0001)
- Nome / Descrição: não podem estar vazios 
- Data de validade: deve ser futura Quantidade / Preço: devem ser positivos;
- CNPJ: validado com formato e dígitos 
- Erros: exibidos em Alert com mensagens explicativas