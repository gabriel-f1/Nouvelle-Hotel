package crud_cliente;

import java.io.IOException;
import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import model.Cliente;
import tela_main_controller.MainLayoutController;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.Parent;
import javafx.scene.Scene;


public class ClientListController {

    @FXML private TableView<Cliente> tableClientes;
    @FXML private TableColumn<Cliente, Long> colId;
    @FXML private TableColumn<Cliente, String> colNome;
    @FXML private TableColumn<Cliente, String> colCpf;
    @FXML private TableColumn<Cliente, String> colEmail;
    @FXML private TableColumn<Cliente, String> colTelefone;
    @FXML private TableColumn<Cliente, String> colCidade;
    @FXML private TableColumn<Cliente, String> colEstado;
    @FXML private Button btnNovoCliente;
    @FXML private Button btnEditarCliente;
    @FXML private Button btnExcluirCliente;

    private final ObservableList<Cliente> dados = FXCollections.observableArrayList();
    private MainLayoutController mainController;

    @FXML
    public void initialize() {
        configurarColunas();
        carregarClientes();
        // As permissões serão configuradas quando o mainController for setado
    }

    public void setMainController(MainLayoutController mainController) {
        this.mainController = mainController;
        configurarPermissoesBotoes();
    }

    private void configurarPermissoesBotoes() {
        if (mainController == null || mainController.getUsuarioLogado() == null) {
            // Permissões padrão restritas se não houver mainController
            btnNovoCliente.setVisible(false);
            btnEditarCliente.setVisible(false);
            btnExcluirCliente.setVisible(false);
            return;
        }

        var usuario = mainController.getUsuarioLogado();
        
        // Verificar permissões específicas
        boolean podeEscreverClientes = usuario.temPermissao("CLIENTES", "WRITE");
        
        btnNovoCliente.setVisible(podeEscreverClientes);
        btnEditarCliente.setVisible(podeEscreverClientes);
        btnExcluirCliente.setVisible(podeEscreverClientes);

        // Se não tem permissão de escrita, desabilitar completamente
        if (!podeEscreverClientes) {
            btnNovoCliente.setDisable(true);
            btnEditarCliente.setDisable(true);
            btnExcluirCliente.setDisable(true);
        }
    }

    private void configurarColunas() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));
        colCpf.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCpf()));
        colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));
        colTelefone.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTelefone()));
        colCidade.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCidade()));
        colEstado.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado()));
    }

    private void carregarClientes() {
        List<Cliente> lista = new DAO<>(Cliente.class).obterTodos(100, 0);
        dados.setAll(lista);
        tableClientes.setItems(dados);
    }

    @FXML
    private void abrirCadastro() {
        try {
            if (!verificarPermissaoEscrita("CLIENTES")) {
                return;
            }
    
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaCadastroCliente.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Cadastrar Novo Cliente - Nouvelle Hotel");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tableClientes.getScene().getWindow());
            
            // Quando a janela for fechada, atualizar a lista
            stage.setOnHidden(e -> carregarClientes());
            
            stage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar tela de cadastro: " + e.getMessage());
        }
    }
    

    @FXML
    private void editarCliente() {
        if (!verificarPermissaoEscrita("CLIENTES")) {
            return;
        }
    
        Cliente selecionado = tableClientes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Seleção Necessária", "Selecione um cliente para editar.");
            return;
        }
    
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaEdicaoCliente.fxml"));
            Parent root = loader.load();
    
            ClientEditController controller = loader.getController();
            controller.setClienteParaEditar(selecionado);
    
            Stage stage = new Stage();
            stage.setTitle("Editar Cliente - Nouvelle Hotel");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tableClientes.getScene().getWindow());
            
            // Quando a janela for fechada, atualizar a lista
            stage.setOnHidden(e -> carregarClientes());
            
            stage.showAndWait();
    
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar tela de edição: " + e.getMessage());
        }
    }

    @FXML
    private void excluirCliente() {
        if (!verificarPermissaoEscrita("CLIENTES")) {
            return;
        }

        Cliente selecionado = tableClientes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Seleção Necessária", "Selecione um cliente para excluir.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Exclusão");
        confirmacao.setHeaderText("Excluir Cliente");
        confirmacao.setContentText("Tem certeza que deseja excluir o cliente " + selecionado.getNome() + "?\nEsta ação não pode ser desfeita.");
        
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == javafx.scene.control.ButtonType.OK) {
                try {
                    new DAO<>(Cliente.class).removerPorIdTransacional(selecionado.getId());
                    carregarClientes();
                    mostrarSucesso("Cliente excluído com sucesso!");
                } catch (Exception e) {
                    mostrarErro("Erro ao excluir cliente: " + e.getMessage());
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
                StackPane painel = (StackPane) tableClientes.getScene().lookup("#painelConteudo");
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

// Método para pesquisar clientes
@FXML
private void pesquisarClientes() {
    String termo = txtPesquisa.getText().trim().toLowerCase();
    
    if (termo.isEmpty()) {
        carregarClientes();
        return;
    }
    
    try {
        DAO<Cliente> dao = new DAO<>(Cliente.class);
        String jpql = "SELECT c FROM Cliente c WHERE LOWER(c.nome) LIKE :termo OR LOWER(c.email) LIKE :termo";
        List<Cliente> clientesFiltrados = dao.consultar(jpql, "%" + termo + "%");
        dados.setAll(clientesFiltrados);
        tableClientes.setItems(dados);
    } catch (Exception e) {
        mostrarErro("Erro ao pesquisar clientes: " + e.getMessage());
    }
}
}