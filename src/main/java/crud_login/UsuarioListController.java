package crud_login;

import java.io.IOException;
import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import model.Usuario;

public class UsuarioListController {

    @FXML private TableView<Usuario> tableUsuarios;
    @FXML private TableColumn<Usuario, Long> colId;
    @FXML private TableColumn<Usuario, String> colUsername;
    @FXML private TableColumn<Usuario, String> colCargo;

    private final ObservableList<Usuario> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColunas();
        carregarUsuarios();
    }

    private void configurarColunas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colCargo.setCellValueFactory(new PropertyValueFactory<>("cargo"));
    }

    private void carregarUsuarios() {
        List<Usuario> lista = new DAO<>(Usuario.class).obterTodos(100, 0);
        dados.setAll(lista);
        tableUsuarios.setItems(dados);
    }

    @FXML
    private void promoverParaGerente() {
        Usuario selecionado = tableUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione um usuário para promover.").showAndWait();
            return;
        }

        if ("GERENTE".equals(selecionado.getCargo())) {
            new Alert(Alert.AlertType.INFORMATION, "Este usuário já é gerente.").showAndWait();
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Promover para Gerente");
        confirmacao.setHeaderText("Promover Usuário");
        confirmacao.setContentText("Tem certeza que deseja promover " + selecionado.getUsername() + " para gerente?");
        
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == javafx.scene.control.ButtonType.OK) {
                try {
                    selecionado.setCargo("GERENTE");
                    new DAO<>(Usuario.class).atualizarTransacional(selecionado);
                    carregarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuário promovido para gerente!").showAndWait();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao promover usuário: " + e.getMessage()).showAndWait();
                }
            }
        });
    }

    @FXML
    private void promoverParaAdmin() {
        Usuario selecionado = tableUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione um usuário para promover.").showAndWait();
            return;
        }

        if ("ADMIN".equals(selecionado.getCargo())) {
            new Alert(Alert.AlertType.INFORMATION, "Este usuário já é administrador.").showAndWait();
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Promover para Admin");
        confirmacao.setHeaderText("Promover Usuário");
        confirmacao.setContentText("Tem certeza que deseja promover " + selecionado.getUsername() + " para administrador?");
        
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == javafx.scene.control.ButtonType.OK) {
                try {
                    selecionado.setCargo("ADMIN");
                    new DAO<>(Usuario.class).atualizarTransacional(selecionado);
                    carregarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuário promovido para administrador!").showAndWait();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao promover usuário: " + e.getMessage()).showAndWait();
                }
            }
        });
    }

    @FXML
    private void rebaixarParaFuncionario() {
        Usuario selecionado = tableUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione um usuário para rebaixar.").showAndWait();
            return;
        }

        if ("FUNCIONARIO".equals(selecionado.getCargo())) {
            new Alert(Alert.AlertType.INFORMATION, "Este usuário já é funcionário.").showAndWait();
            return;
        }

        // Não permitir rebaixar o admin padrão
        if ("admin".equals(selecionado.getUsername())) {
            new Alert(Alert.AlertType.WARNING, "Não é possível rebaixar o administrador padrão.").showAndWait();
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Rebaixar para Funcionário");
        confirmacao.setHeaderText("Rebaixar Usuário");
        confirmacao.setContentText("Tem certeza que deseja rebaixar " + selecionado.getUsername() + " para funcionário?");
        
        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == javafx.scene.control.ButtonType.OK) {
                try {
                    selecionado.setCargo("FUNCIONARIO");
                    new DAO<>(Usuario.class).atualizarTransacional(selecionado);
                    carregarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuário rebaixado para funcionário!").showAndWait();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao rebaixar usuário: " + e.getMessage()).showAndWait();
                }
            }
        });
    }

    @FXML
    private void voltarParaDashboard() {
        try {
            Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaDashboard.fxml"));
            StackPane painel = (StackPane) tableUsuarios.getScene().lookup("#painelConteudo");
            painel.getChildren().setAll(tela);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}