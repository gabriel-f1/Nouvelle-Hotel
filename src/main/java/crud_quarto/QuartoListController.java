package crud_quarto;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Quarto;
import tela_main_controller.MainLayoutController;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;

public class QuartoListController {

    @FXML private TableView<Quarto> tableQuartos;
    @FXML private TableColumn<Quarto, Long> colId;
    @FXML private TableColumn<Quarto, String> colNumero;
    @FXML private TableColumn<Quarto, String> colTipo;
    @FXML private TableColumn<Quarto, String> colStatus;
    @FXML private TableColumn<Quarto, String> colDataEntrada;
    @FXML private TableColumn<Quarto, String> colDataSaida;
    @FXML private TableColumn<Quarto, String> colCliente;
    @FXML private TableColumn<Quarto, Double> colPrecoDiaria;
    @FXML private Button btnNovoQuarto;
    @FXML private Button btnEditarQuarto;
    @FXML private Button btnExcluirQuarto;

    private final ObservableList<Quarto> dados = FXCollections.observableArrayList();
    private MainLayoutController mainController;

    @FXML
    public void initialize() {
        configurarColunas();
        carregarQuartos();
        // As permissões serão configuradas quando o mainController for setado
    }

    public void setMainController(MainLayoutController mainController) {
        this.mainController = mainController;
        configurarPermissoesBotoes();
    }

    private void configurarPermissoesBotoes() {
        if (mainController == null || mainController.getUsuarioLogado() == null) {
            // Permissões padrão restritas se não houver mainController
            btnNovoQuarto.setVisible(false);
            btnEditarQuarto.setVisible(false);
            btnExcluirQuarto.setVisible(false);
            return;
        }

        var usuario = mainController.getUsuarioLogado();
        
        // Verificar permissões específicas
        boolean podeEscreverQuartos = usuario.temPermissao("QUARTOS", "WRITE");
        
        btnNovoQuarto.setVisible(podeEscreverQuartos);
        btnEditarQuarto.setVisible(podeEscreverQuartos);
        btnExcluirQuarto.setVisible(podeEscreverQuartos);

        // Se não tem permissão de escrita, desabilitar completamente
        if (!podeEscreverQuartos) {
            btnNovoQuarto.setDisable(true);
            btnEditarQuarto.setDisable(true);
            btnExcluirQuarto.setDisable(true);
        }
    }

    private void configurarColunas() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNumero.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNumero()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));
        
        colDataEntrada.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataEntrada() != null
                    ? c.getValue().getDataEntrada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "Não definida"
            )
        );
        
        colDataSaida.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataSaida() != null
                    ? c.getValue().getDataSaida().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "Não definida"
            )
        );
        
        colCliente.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getCliente() != null
                    ? c.getValue().getCliente().getNome()
                    : "Nenhum"
            )
        );
        
        colPrecoDiaria.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getPrecoDiaria()));
    }

    private void carregarQuartos() {
        List<Quarto> lista = new DAO<>(Quarto.class).obterTodos(100, 0);
        dados.setAll(lista);
        tableQuartos.setItems(dados);
    }

@FXML
private void abrirCadastro() {
    try {
        if (!verificarPermissaoEscrita("QUARTOS")) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaCadastroQuarto.fxml"));
        Parent root = loader.load();
        
        Stage stage = new Stage();
        stage.setTitle("Cadastrar Novo Quarto - Nouvelle Hotel");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(tableQuartos.getScene().getWindow());
        
        // Quando a janela for fechada, atualizar a lista
        stage.setOnHidden(e -> carregarQuartos());
        
        stage.showAndWait();
        
    } catch (IOException e) {
        e.printStackTrace();
        mostrarErro("Erro ao carregar tela de cadastro: " + e.getMessage());
    }
}

@FXML
private void editarQuarto() {
    if (!verificarPermissaoEscrita("QUARTOS")) {
        return;
    }

    Quarto selecionado = tableQuartos.getSelectionModel().getSelectedItem();
    if (selecionado == null) {
        mostrarAlerta("Seleção Necessária", "Selecione um quarto para editar.");
        return;
    }

    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaEdicaoQuarto.fxml"));
        Parent root = loader.load();

        QuartoEditController controller = loader.getController();
        controller.setQuartoParaEditar(selecionado);

        Stage stage = new Stage();
        stage.setTitle("Editar Quarto - Nouvelle Hotel");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(tableQuartos.getScene().getWindow());
        
        // Quando a janela for fechada, atualizar a lista
        stage.setOnHidden(e -> carregarQuartos());
        
        stage.showAndWait();

    } catch (IOException e) {
        e.printStackTrace();
        mostrarErro("Erro ao carregar tela de edição: " + e.getMessage());
    }
}

    @FXML
    private void excluirQuarto() {
        if (!verificarPermissaoEscrita("QUARTOS")) {
            return;
        }

        Quarto selecionado = tableQuartos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Seleção Necessária", "Selecione um quarto para excluir.");
            return;
        }

        // Verificar se o quarto está ocupado ou reservado
        if ("Ocupado".equals(selecionado.getStatus()) || "Reservado".equals(selecionado.getStatus())) {
            mostrarAlerta("Quarto em Uso", 
                "Não é possível excluir o quarto " + selecionado.getNumero() + 
                " porque está " + selecionado.getStatus().toLowerCase() + ".\n\n" +
                "Altere o status do quarto para 'Disponível' antes de excluí-lo.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Exclusão");
        confirmacao.setHeaderText("Excluir Quarto");
        confirmacao.setContentText("Tem certeza que deseja excluir o quarto " + selecionado.getNumero() + "?\nEsta ação não pode ser desfeita.");
        
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == javafx.scene.control.ButtonType.OK) {
                try {
                    new DAO<>(Quarto.class).removerPorIdTransacional(selecionado.getId());
                    carregarQuartos();
                    mostrarSucesso("Quarto excluído com sucesso!");
                } catch (Exception e) {
                    mostrarErro("Erro ao excluir quarto: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void voltarParaBoasVindas() {
        try {
            if (mainController != null) {
                mainController.abrirBoasVindas();
            } else {
                Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaBoasVindas.fxml"));
                StackPane painel = (StackPane) tableQuartos.getScene().lookup("#painelConteudo");
                painel.getChildren().setAll(tela);
            }
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao voltar: " + e.getMessage());
        }
    }

    private boolean verificarPermissaoEscrita(String recurso) {
        if (mainController == null || mainController.getUsuarioLogado() == null) {
            mostrarAlertaSemPermissao();
            return false;
        }

        if (!mainController.getUsuarioLogado().temPermissao(recurso, "WRITE")) {
            mostrarAlertaSemPermissao();
            return false;
        }

        return true;
    }

    private void mostrarAlertaSemPermissao() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Permissão Negada");
        alert.setHeaderText("Acesso Restrito");
        alert.setContentText("Você não tem permissão para executar esta ação.\n\nEntre em contato com o administrador do sistema para solicitar acesso.");
        alert.showAndWait();
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarSucesso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sucesso");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    @FXML private TextField txtPesquisa;

// Método para pesquisar quartos
@FXML
private void pesquisarQuartos() {
    String termo = txtPesquisa.getText().trim().toLowerCase();
    
    if (termo.isEmpty()) {
        carregarQuartos();
        return;
    }
    
    try {
        DAO<Quarto> dao = new DAO<>(Quarto.class);
        String jpql = "SELECT q FROM Quarto q WHERE LOWER(q.numero) LIKE :termo OR LOWER(q.tipo) LIKE :termo";
        List<Quarto> quartosFiltrados = dao.consultar(jpql, "%" + termo + "%");
        dados.setAll(quartosFiltrados);
        tableQuartos.setItems(dados);
    } catch (Exception e) {
        mostrarErro("Erro ao pesquisar quartos: " + e.getMessage());
    }
}
}