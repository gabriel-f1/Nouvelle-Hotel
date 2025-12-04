package crud_cliente;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.regex.Pattern;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Cliente;
import model.Usuario;

public class ClientCreateController {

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

    // Padrões de validação
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONE_PATTERN = Pattern.compile("^\\(\\d{2}\\)\\s\\d{4,5}-\\d{4}$");

    @FXML
    public void initialize() {
        comboGenero.getItems().addAll("Masculino", "Feminino", "Outro");
        comboEstado.getItems().addAll("AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", 
                                    "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", 
                                    "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");
        
        configurarFormatadores();
        configurarValidacoesEmTempoReal();
    }

    private void configurarFormatadores() {
        // Formatação automática do CPF
        txtCpf.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            
            String digitsOnly = newValue.replaceAll("[^\\d]", "");
            if (digitsOnly.length() <= 11) {
                if (digitsOnly.length() <= 3) {
                    txtCpf.setText(digitsOnly);
                } else if (digitsOnly.length() <= 6) {
                    txtCpf.setText(digitsOnly.replaceAll("(\\d{3})(\\d+)", "$1.$2"));
                } else if (digitsOnly.length() <= 9) {
                    txtCpf.setText(digitsOnly.replaceAll("(\\d{3})(\\d{3})(\\d+)", "$1.$2.$3"));
                } else {
                    txtCpf.setText(digitsOnly.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d+)", "$1.$2.$3-$4"));
                }
            }
        });

        // Formatação automática do telefone
        txtTelefone.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            
            String digitsOnly = newValue.replaceAll("[^\\d]", "");
            if (digitsOnly.length() <= 11) {
                if (digitsOnly.length() <= 2) {
                    txtTelefone.setText(digitsOnly);
                } else if (digitsOnly.length() <= 6) {
                    txtTelefone.setText(digitsOnly.replaceAll("(\\d{2})(\\d+)", "($1) $2"));
                } else if (digitsOnly.length() <= 10) {
                    txtTelefone.setText(digitsOnly.replaceAll("(\\d{2})(\\d{4})(\\d+)", "($1) $2-$3"));
                } else {
                    txtTelefone.setText(digitsOnly.replaceAll("(\\d{2})(\\d{5})(\\d+)", "($1) $2-$3"));
                }
            }
        });

        // Formatação automática do CEP
        txtCep.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            
            String digitsOnly = newValue.replaceAll("[^\\d]", "");
            if (digitsOnly.length() <= 8) {
                if (digitsOnly.length() <= 5) {
                    txtCep.setText(digitsOnly);
                } else {
                    txtCep.setText(digitsOnly.replaceAll("(\\d{5})(\\d+)", "$1-$2"));
                }
            }
        });
    }

    private void configurarValidacoesEmTempoReal() {
        // Validação em tempo real do email
        txtEmail.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                if (!EMAIL_PATTERN.matcher(newValue).matches()) {
                    colocarBordaVermelha(txtEmail);
                } else {
                    colocarBordaVerde(txtEmail);
                }
            } else {
                txtEmail.setStyle("");
            }
        });

        // Validação em tempo real da data de nascimento
        dateDataNascimento.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (newValue.isAfter(LocalDate.now())) {
                    colocarBordaVermelha(dateDataNascimento);
                } else {
                    Period idade = Period.between(newValue, LocalDate.now());
                    if (idade.getYears() < 18) {
                        colocarBordaVermelha(dateDataNascimento);
                    } else {
                        colocarBordaVerde(dateDataNascimento);
                    }
                }
            } else {
                dateDataNascimento.setStyle("");
            }
        });
    }

    private void limparEstiloErro() {
        Control[] campos = {txtNome, txtCpf, txtRg, dateDataNascimento, comboGenero, 
                          txtEmail, txtTelefone, txtEndereco, txtCidade, comboEstado, txtCep};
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

    private boolean validarCamposComVisual() {
        limparEstiloErro();
        boolean valido = true;
        StringBuilder erros = new StringBuilder();

        // 🔴 Nome (obrigatório)
        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtNome);
            valido = false;
            erros.append("• Nome é obrigatório\n");
        } else if (txtNome.getText().trim().length() < 3) {
            colocarBordaVermelha(txtNome);
            valido = false;
            erros.append("• Nome deve ter pelo menos 3 caracteres\n");
        } else {
            colocarBordaVerde(txtNome);
        }

        // 🔴 CPF (obrigatório e válido)
        String cpf = txtCpf.getText();
        if (cpf == null || cpf.trim().isEmpty()) {
            colocarBordaVermelha(txtCpf);
            valido = false;
            erros.append("• CPF é obrigatório\n");
        } else {
            String cpfNumerico = cpf.replaceAll("[^\\d]", "");
            if (cpfNumerico.length() != 11) {
                colocarBordaVermelha(txtCpf);
                valido = false;
                erros.append("• CPF deve ter 11 dígitos\n");
            } else if (!validarCPF(cpfNumerico)) {
                colocarBordaVermelha(txtCpf);
                valido = false;
                erros.append("• CPF inválido\n");
            } else {
                // Verificar duplicidade no banco
                DAO<Cliente> dao = new DAO<>(Cliente.class);
                String jpql = "SELECT c FROM Cliente c WHERE c.cpf = :cpf";
                List<Cliente> clientesExistentes = dao.consultar(jpql, cpfNumerico);
                
                if (!clientesExistentes.isEmpty()) {
                    colocarBordaVermelha(txtCpf);
                    valido = false;
                    erros.append("• CPF já cadastrado no sistema\n");
                } else {
                    colocarBordaVerde(txtCpf);
                }
            }
        }

        // 🟡 RG (opcional, mas se preenchido deve ter formato)
        String rg = txtRg.getText();
        if (rg != null && !rg.trim().isEmpty() && rg.length() < 5) {
            colocarBordaAmarela(txtRg);
            erros.append("• RG deve ter pelo menos 5 caracteres (opcional)\n");
        } else if (rg != null && !rg.trim().isEmpty()) {
            colocarBordaVerde(txtRg);
        }

        // 🔴 Data de Nascimento (obrigatória e válida)
        if (dateDataNascimento.getValue() == null) {
            colocarBordaVermelha(dateDataNascimento);
            valido = false;
            erros.append("• Data de nascimento é obrigatória\n");
        } else if (dateDataNascimento.getValue().isAfter(LocalDate.now())) {
            colocarBordaVermelha(dateDataNascimento);
            valido = false;
            erros.append("• Data de nascimento não pode ser futura\n");
        } else {
            Period idade = Period.between(dateDataNascimento.getValue(), LocalDate.now());
            if (idade.getYears() < 18) {
                colocarBordaVermelha(dateDataNascimento);
                valido = false;
                erros.append("• Cliente deve ser maior de 18 anos\n");
            } else {
                colocarBordaVerde(dateDataNascimento);
            }
        }

        // 🔴 Gênero (obrigatório)
        if (comboGenero.getValue() == null) {
            colocarBordaVermelha(comboGenero);
            valido = false;
            erros.append("• Gênero é obrigatório\n");
        } else {
            colocarBordaVerde(comboGenero);
        }

        // 🔴 Email (obrigatório e válido)
        String email = txtEmail.getText();
        if (email == null || email.trim().isEmpty()) {
            colocarBordaVermelha(txtEmail);
            valido = false;
            erros.append("• Email é obrigatório\n");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            colocarBordaVermelha(txtEmail);
            valido = false;
            erros.append("• Email inválido\n");
        } else {
            colocarBordaVerde(txtEmail);
        }

        // 🔴 Telefone (obrigatório)
        String telefone = txtTelefone.getText();
        if (telefone == null || telefone.trim().isEmpty()) {
            colocarBordaVermelha(txtTelefone);
            valido = false;
            erros.append("• Telefone é obrigatório\n");
        } else {
            String telefoneNumerico = telefone.replaceAll("[^\\d]", "");
            if (telefoneNumerico.length() < 10 || telefoneNumerico.length() > 11) {
                colocarBordaVermelha(txtTelefone);
                valido = false;
                erros.append("• Telefone deve ter 10 ou 11 dígitos\n");
            } else {
                colocarBordaVerde(txtTelefone);
            }
        }

        // 🔴 Endereço (obrigatório)
        if (txtEndereco.getText() == null || txtEndereco.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtEndereco);
            valido = false;
            erros.append("• Endereço é obrigatório\n");
        } else if (txtEndereco.getText().trim().length() < 5) {
            colocarBordaVermelha(txtEndereco);
            valido = false;
            erros.append("• Endereço deve ter pelo menos 5 caracteres\n");
        } else {
            colocarBordaVerde(txtEndereco);
        }

        // 🔴 Cidade (obrigatória)
        if (txtCidade.getText() == null || txtCidade.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtCidade);
            valido = false;
            erros.append("• Cidade é obrigatória\n");
        } else {
            colocarBordaVerde(txtCidade);
        }

        // 🔴 Estado (obrigatório)
        if (comboEstado.getValue() == null) {
            colocarBordaVermelha(comboEstado);
            valido = false;
            erros.append("• Estado é obrigatório\n");
        } else {
            colocarBordaVerde(comboEstado);
        }

        // 🟡 CEP (opcional, mas se preenchido deve ser válido)
        String cep = txtCep.getText();
        if (cep != null && !cep.trim().isEmpty()) {
            String cepNumerico = cep.replaceAll("[^\\d]", "");
            if (cepNumerico.length() != 8) {
                colocarBordaAmarela(txtCep);
                erros.append("• CEP deve ter 8 dígitos (opcional)\n");
            } else {
                colocarBordaVerde(txtCep);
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

    private boolean validarCPF(String cpf) {
        if (cpf == null || cpf.length() != 11 || cpf.matches(cpf.charAt(0) + "{11}")) {
            return false;
        }

        try {
            int[] digits = new int[11];
            for (int i = 0; i < 11; i++) {
                digits[i] = Character.getNumericValue(cpf.charAt(i));
            }

            // Calcula primeiro dígito verificador
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += digits[i] * (10 - i);
            }
            int firstDigit = 11 - (sum % 11);
            if (firstDigit >= 10) firstDigit = 0;

            // Calcula segundo dígito verificador
            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += digits[i] * (11 - i);
            }
            int secondDigit = 11 - (sum % 11);
            if (secondDigit >= 10) secondDigit = 0;

            return digits[9] == firstDigit && digits[10] == secondDigit;
        } catch (Exception e) {
            return false;
        }
    }

    @FXML
    private void salvarCliente() {
        try {
            if (!validarCamposComVisual()) {
                return;
            }
    
            // Coleta e formata os dados
            String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().replaceAll("[^\\d]", "");
            String rg = txtRg.getText() != null ? txtRg.getText().trim() : null;
            LocalDate dataNascimento = dateDataNascimento.getValue();
            String genero = comboGenero.getValue();
            String email = txtEmail.getText().trim();
            String telefone = txtTelefone.getText().replaceAll("[^\\d]", "");
            String endereco = txtEndereco.getText().trim();
            String cidade = txtCidade.getText().trim();
            String estado = comboEstado.getValue();
            String cep = txtCep.getText() != null ? txtCep.getText().replaceAll("[^\\d]", "") : null;
            String obs = txtObservacoes.getText() != null ? txtObservacoes.getText().trim() : null;
    
            Cliente novo = new Cliente(nome, cpf, rg, dataNascimento, genero, email, 
                                    telefone, endereco, cidade, estado, cep, obs);
    
              new DAO<>(Cliente.class).incluirTransacional(novo);

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Cliente Cadastrado");
        alerta.setHeaderText("Sucesso!");
        alerta.setContentText("Cliente salvo com sucesso!");
        alerta.showAndWait();

        // Fechar a janela após salvar
        Stage stage = (Stage) txtNome.getScene().getWindow();
        stage.close();

    } catch (Exception e) {
        e.printStackTrace();
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText("Falha ao salvar cliente");
        alerta.setContentText("Erro: " + e.getMessage());
        alerta.showAndWait();
    }
}

    @FXML
    private void limparCampos() {
        txtNome.clear();
        txtCpf.clear();
        txtRg.clear();
        dateDataNascimento.setValue(null);
        comboGenero.setValue(null);
        txtEmail.clear();
        txtTelefone.clear();
        txtEndereco.clear();
        txtCidade.clear();
        comboEstado.setValue(null);
        txtCep.clear();
        txtObservacoes.clear();
        limparEstiloErro();
    }
}