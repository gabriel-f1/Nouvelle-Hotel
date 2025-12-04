package crud_cliente;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Cliente;

public class ClientEditController {

    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtRg;
    @FXML private DatePicker dateDataNascimento;
    @FXML private ComboBox<String> comboGenero;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEndereco;
    @FXML private TextField txtCidade;
    @FXML private ComboBox<String> comboEstado;
    @FXML private TextField txtCep;
    @FXML private TextArea txtObservacoes;

    private Cliente clienteParaEditar;

    @FXML
    public void initialize() {
        comboGenero.getItems().addAll("Masculino", "Feminino", "Outro");
        comboEstado.getItems().addAll("AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", 
                                    "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", 
                                    "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");
    }

    public void setClienteParaEditar(Cliente cliente) {
        this.clienteParaEditar = cliente;
        preencherCamposComDados();
    }

    private void preencherCamposComDados() {
        if (clienteParaEditar != null) {
            txtNome.setText(clienteParaEditar.getNome());
            txtCpf.setText(clienteParaEditar.getCpf());
            txtRg.setText(clienteParaEditar.getRg());
            dateDataNascimento.setValue(clienteParaEditar.getDataNascimento());
            comboGenero.setValue(clienteParaEditar.getGenero());
            txtEmail.setText(clienteParaEditar.getEmail());
            txtTelefone.setText(clienteParaEditar.getTelefone());
            txtEndereco.setText(clienteParaEditar.getEndereco());
            txtCidade.setText(clienteParaEditar.getCidade());
            comboEstado.setValue(clienteParaEditar.getEstado());
            txtCep.setText(clienteParaEditar.getCep());
            txtObservacoes.setText(clienteParaEditar.getObservacoes());
        }
    }

    private void colocarBordaVermelha(Control campo) {
        campo.setStyle("-fx-border-color: red; -fx-border-width: 2;");
    }

    private boolean validarCampos() {
        boolean valido = true;

        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtNome);
            valido = false;
        }

        if (txtCpf.getText() == null || txtCpf.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtCpf);
            valido = false;
        }

        return valido;
    }

    @FXML
    private void atualizarCliente() {
        try {
            if (!validarCampos()) {
                Alert alerta = new Alert(Alert.AlertType.WARNING);
                alerta.setTitle("Campos Obrigatórios");
                alerta.setHeaderText("Preencha os campos obrigatórios.");
                alerta.setContentText("Os campos com borda vermelha são obrigatórios.");
                alerta.showAndWait();
                return;
            }

            // Atualiza os dados do cliente
            clienteParaEditar.setNome(txtNome.getText());
            clienteParaEditar.setCpf(txtCpf.getText());
            clienteParaEditar.setRg(txtRg.getText());
            clienteParaEditar.setDataNascimento(dateDataNascimento.getValue());
            clienteParaEditar.setGenero(comboGenero.getValue());
            clienteParaEditar.setEmail(txtEmail.getText());
            clienteParaEditar.setTelefone(txtTelefone.getText());
            clienteParaEditar.setEndereco(txtEndereco.getText());
            clienteParaEditar.setCidade(txtCidade.getText());
            clienteParaEditar.setEstado(comboEstado.getValue());
            clienteParaEditar.setCep(txtCep.getText());
            clienteParaEditar.setObservacoes(txtObservacoes.getText());

            new DAO<>(Cliente.class).atualizarTransacional(clienteParaEditar);

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Cliente");
            alerta.setHeaderText("Sucesso");
            alerta.setContentText("Cliente atualizado com sucesso!");
            alerta.showAndWait();

            voltarParaLista();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro");
            alerta.setHeaderText("Falha ao atualizar cliente");
            alerta.setContentText("Erro: " + e.getMessage());
            alerta.showAndWait();
        }
    }
@FXML
private void voltarParaLista() {
    // Fecha a janela atual em vez de redirecionar
    Stage stage = (Stage) txtNome.getScene().getWindow(); // Para ClientEditController
    // Stage stage = (Stage) txtNumero.getScene().getWindow(); // Para QuartoEditController
    stage.close();
}

    @FXML
    private void limparCampos() {
        preencherCamposComDados(); // Restaura os dados originais
    }
}