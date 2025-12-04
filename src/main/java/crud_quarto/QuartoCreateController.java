package crud_quarto;

import java.util.List;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Quarto;

/**
 * QuartoCreateController -----------------------------------------
 * Controller gerencia a tela de cadastro de quartos.
 */
public class QuartoCreateController {

    @FXML private TextField txtNumero;
    @FXML private ComboBox<String> comboTipo;
    @FXML private ComboBox<String> comboStatus;
    @FXML private TextField txtPrecoDiaria;
    @FXML private TextArea txtObservacoes;

    /**
     * Método de inicialização
     */
    @FXML
    public void initialize() {
        // Adiciona opções ao ComboBox de status
        comboStatus.getItems().addAll("Disponível", "Em limpeza", "Em manutenção", "Reservado");
        // Note: "Ocupado" não está disponível no cadastro inicial

        // Adiciona opções ao ComboBox de tipo
        comboTipo.getItems().addAll("Standard", "Luxo", "Suíte", "Suíte Presidencial", "Familiar");

        configurarValidacaoPreco();
        configurarValidacoesEmTempoReal();
    }

    private void configurarValidacaoPreco() {
        txtPrecoDiaria.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.matches("\\d*(\\.\\d*)?")) {
                txtPrecoDiaria.setText(oldValue);
            }
        });
    }

    private void configurarValidacoesEmTempoReal() {
        // Validação em tempo real do número do quarto
        txtNumero.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                // Verificar se número já existe
                DAO<Quarto> dao = new DAO<>(Quarto.class);
                String jpql = "SELECT q FROM Quarto q WHERE q.numero = :numero";
                List<Quarto> quartosExistentes = dao.consultar(jpql, newValue.trim());
                
                if (!quartosExistentes.isEmpty()) {
                    colocarBordaVermelha(txtNumero);
                } else {
                    colocarBordaVerde(txtNumero);
                }
            } else {
                txtNumero.setStyle("");
            }
        });

        // Validação em tempo real do preço
        txtPrecoDiaria.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                try {
                    double preco = Double.parseDouble(newValue);
                    if (preco < 0) {
                        colocarBordaVermelha(txtPrecoDiaria);
                    } else if (preco < 50) {
                        colocarBordaAmarela(txtPrecoDiaria);
                    } else {
                        colocarBordaVerde(txtPrecoDiaria);
                    }
                } catch (NumberFormatException e) {
                    colocarBordaVermelha(txtPrecoDiaria);
                }
            } else {
                txtPrecoDiaria.setStyle("");
            }
        });
    }

    private void limparEstiloErro() {
        Control[] campos = {txtNumero, comboTipo, comboStatus, txtPrecoDiaria};
        for (Control campo : campos) {
            campo.setStyle("");
        }
    }

    private void colocarBordaVermelha(Control campo) {
        campo.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-border-radius: 4;");
    }

    private void colocarBordaVerde(Control campo) {
        campo.setStyle("-fx-border-color: #27ae60; -fx-border-width: 1; -fx-border-radius: 4;");
    }

    private void colocarBordaAmarela(Control campo) {
        campo.setStyle("-fx-border-color: #f39c12; -fx-border-width: 1; -fx-border-radius: 4;");
    }

    /**
     * Validação com realce visual dos campos obrigatórios
     */
    private boolean validarCamposComVisual() {
        limparEstiloErro();
        boolean valido = true;
        StringBuilder erros = new StringBuilder();

        // 🔴 Número (obrigatório e único)
        if (txtNumero.getText() == null || txtNumero.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtNumero);
            valido = false;
            erros.append("• Número do quarto é obrigatório\n");
        } else {
            String numero = txtNumero.getText().trim();
            // Verificar se número já existe
            DAO<Quarto> dao = new DAO<>(Quarto.class);
            String jpql = "SELECT q FROM Quarto q WHERE q.numero = :numero";
            List<Quarto> quartosExistentes = dao.consultar(jpql, numero);
            
            if (!quartosExistentes.isEmpty()) {
                colocarBordaVermelha(txtNumero);
                valido = false;
                erros.append("• Este número de quarto já está cadastrado\n");
            } else {
                colocarBordaVerde(txtNumero);
            }
        }

        // 🔴 Tipo (obrigatório)
        if (comboTipo.getValue() == null) {
            colocarBordaVermelha(comboTipo);
            valido = false;
            erros.append("• Tipo do quarto é obrigatório\n");
        } else {
            colocarBordaVerde(comboTipo);
        }

        // 🔴 Status (obrigatório)
        if (comboStatus.getValue() == null) {
            colocarBordaVermelha(comboStatus);
            valido = false;
            erros.append("• Status do quarto é obrigatório\n");
        } else {
            // Lógica: No cadastro inicial, quarto não pode ser "Ocupado"
            if ("Ocupado".equals(comboStatus.getValue())) {
                colocarBordaVermelha(comboStatus);
                valido = false;
                erros.append("• Quarto novo não pode estar 'Ocupado'. Use 'Disponível', 'Reservado', etc.\n");
            } else {
                colocarBordaVerde(comboStatus);
            }
        }

        // 🔴 Preço (obrigatório e válido)
        String precoText = txtPrecoDiaria.getText();
        if (precoText == null || precoText.trim().isEmpty()) {
            colocarBordaVermelha(txtPrecoDiaria);
            valido = false;
            erros.append("• Preço da diária é obrigatório\n");
        } else {
            try {
                double preco = Double.parseDouble(precoText);
                if (preco < 0) {
                    colocarBordaVermelha(txtPrecoDiaria);
                    valido = false;
                    erros.append("• Preço não pode ser negativo\n");
                } else if (preco < 50) {
                    colocarBordaAmarela(txtPrecoDiaria);
                    erros.append("• Preço muito baixo para um quarto de hotel\n");
                } else if (preco > 5000) {
                    colocarBordaAmarela(txtPrecoDiaria);
                    erros.append("• Preço muito alto. Verifique se está correto\n");
                } else {
                    colocarBordaVerde(txtPrecoDiaria);
                }
            } catch (NumberFormatException e) {
                colocarBordaVermelha(txtPrecoDiaria);
                valido = false;
                erros.append("• Preço deve ser um número válido\n");
            }
        }

        // Mostrar erros acumulados
        if (!valido) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Campos Inválidos");
            alerta.setHeaderText("Corrija os seguintes problemas:");
            alerta.setContentText(erros.toString());
            alerta.showAndWait();
        }

        return valido;
    }

    @FXML
    private void salvarQuarto() {
        try {
            if (!validarCamposComVisual()) {
                return;
            }

            // Coleta os dados da tela
            String numero = txtNumero.getText().trim();
            String status = comboStatus.getValue();
            String tipo = comboTipo.getValue();
            
            Double precoDiaria = Double.parseDouble(txtPrecoDiaria.getText());
            String obs = txtObservacoes.getText() != null ? txtObservacoes.getText().trim() : null;

            Quarto novo = new Quarto(numero, tipo, status, null, null, null, precoDiaria, obs);

  new DAO<>(Quarto.class).incluirTransacional(novo);

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Quarto Cadastrado");
        alerta.setHeaderText("Sucesso!");
        alerta.setContentText("Quarto salvo com sucesso!");
        alerta.showAndWait();

        // Fechar a janela após salvar
        Stage stage = (Stage) txtNumero.getScene().getWindow();
        stage.close();

    } catch (Exception e) {
        e.printStackTrace();
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText("Falha ao salvar quarto");
        alerta.setContentText("Erro: " + e.getMessage());
        alerta.showAndWait();
    }
}

    /**
     * Limpa todos os campos da tela, deixando prontos para um novo cadastro.
     */
    @FXML
    private void limparCampos() {
        txtNumero.clear();
        comboStatus.setValue(null);
        comboTipo.setValue(null);
        txtPrecoDiaria.clear();
        txtObservacoes.clear();
        limparEstiloErro();
    }
}