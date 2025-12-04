package crud_login;

import java.io.IOException;
import java.util.List;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Usuario;
import tela_main_controller.MainLayoutController; // IMPORT ADICIONADO

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMessage;

    private final String ADMIN_USERNAME = "admin";
    private final String ADMIN_PASSWORD = "GerenciadorQuartos123@";

    @FXML
    private void initialize() {
        verificarAdminPadrao();
    }

    private void verificarAdminPadrao() {
        try {
            DAO<Usuario> dao = new DAO<>(Usuario.class);
            String jpql = "SELECT u FROM Usuario u WHERE u.username = :username";
            List<Usuario> usuarios = dao.consultar(jpql, ADMIN_USERNAME);
            
            if (usuarios.isEmpty()) {
                // Criar admin padrão
                Usuario admin = new Usuario(ADMIN_USERNAME, ADMIN_PASSWORD, "ADMIN");
                dao.incluirTransacional(admin);
                System.out.println("Admin padrão criado: " + ADMIN_USERNAME);
            }
        } catch (Exception e) {
            System.err.println("Erro ao verificar admin padrão: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Por favor, preencha todos os campos.");
            return;
        }

        // Verificar se é o admin
        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            abrirSistemaAdmin();
            return;
        }

        // Verificar no banco de dados
        try {
            DAO<Usuario> dao = new DAO<>(Usuario.class);
            String jpql = "SELECT u FROM Usuario u WHERE u.username = :username AND u.password = :password";
            List<Usuario> usuarios = dao.consultar(jpql, username, password);
            
            if (!usuarios.isEmpty()) {
                Usuario usuario = usuarios.get(0);
                abrirSistemaComPermissoes(usuario);
            } else {
                lblMessage.setText("Usuário ou senha inválidos.");
            }
        } catch (Exception e) {
            mostrarErro("Erro ao autenticar: " + e.getMessage());
        }
    }

    private void abrirSistemaComPermissoes(Usuario usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/MainLayout.fxml"));
            Parent root = loader.load();
            
            // Passar o usuário logado para o controller principal
            MainLayoutController controller = loader.getController();
            controller.setUsuarioLogado(usuario);
            
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("🏨 Sistema de Gestão Hoteleira - Nouvelle");
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar o sistema: " + e.getMessage());
        }
    }

    private void abrirSistemaAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/MainLayout.fxml"));
            Parent root = loader.load();
            
            // Criar usuário admin para passar para o controller
            Usuario admin = new Usuario(ADMIN_USERNAME, ADMIN_PASSWORD, "ADMIN");
            MainLayoutController controller = loader.getController();
            controller.setUsuarioLogado(admin);
            
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("🏨 Sistema de Gestão Hoteleira - Nouvelle");
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar o sistema: " + e.getMessage());
        }
    }

    @FXML
    private void handleCadastrar() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/telas/view/TelaCadastroUsuario.fxml"));
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Cadastro de Usuário - Nouvelle Hotel");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir cadastro: " + e.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}