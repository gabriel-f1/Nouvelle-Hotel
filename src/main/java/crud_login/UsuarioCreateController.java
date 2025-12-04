package crud_login;

import java.util.List;
import java.util.regex.Pattern;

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

public class UsuarioCreateController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Label lblMessage;

    private static final Pattern SENHA_PATTERN = 
        Pattern.compile("^(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$");

    @FXML
    private void salvarUsuario() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            lblMessage.setText("Por favor, preencha todos os campos.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            lblMessage.setText("As senhas não coincidem.");
            return;
        }

        if (!validarSenha(password)) {
            lblMessage.setText("A senha deve ter pelo menos 8 caracteres, incluindo uma letra maiúscula e um caractere especial.");
            return;
        }

        // Verificar se o usuário já existe
        try {
            DAO<Usuario> dao = new DAO<>(Usuario.class);
            String jpql = "SELECT u FROM Usuario u WHERE u.username = :username";
            List<Usuario> usuarios = dao.consultar(jpql, username);
            
            if (!usuarios.isEmpty()) {
                lblMessage.setText("Este nome de usuário já está em uso.");
                return;
            }

            // Criar novo usuário
            Usuario novoUsuario = new Usuario(username, password, "FUNCIONARIO");
            dao.incluirTransacional(novoUsuario);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Cadastro Realizado");
            alert.setHeaderText("Sucesso!");
            alert.setContentText("Usuário cadastrado com sucesso! Agora você pode fazer login.");
            alert.showAndWait();

            voltarParaLogin();

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Erro ao cadastrar usuário: " + e.getMessage());
        }
    }

    private boolean validarSenha(String senha) {
        return SENHA_PATTERN.matcher(senha).matches();
    }

    @FXML
    private void voltarParaLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/telas/view/TelaLogin.fxml"));
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Login - Nouvelle Hotel");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}