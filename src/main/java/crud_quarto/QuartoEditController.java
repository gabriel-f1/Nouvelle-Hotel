package crud_quarto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import model.Cliente;
import model.Quarto;

public class QuartoEditController {

    @FXML private TextField txtNumero;
    @FXML private DatePicker dateEntrada;
    @FXML private DatePicker dateSaida;
    @FXML private ComboBox<String> comboTipo;
    @FXML private ComboBox<String> comboStatus;
    @FXML private ComboBox<Cliente> comboCliente;
    @FXML private TextField txtPrecoDiaria;
    @FXML private TextArea txtObservacoes;
    @FXML private Label lblDiasHospedagem;
    @FXML private Label lblValorTotal;
    @FXML private Label lblStatusInfo;

    private Quarto quartoParaEditar;
    private String statusOriginal;
    private Cliente clienteOriginal;
    
    // Definição das transições de status permitidas
    private final Map<String, List<String>> transicoesPermitidas = new HashMap<>();
    
    // Status que permitem ter cliente associado
    private final List<String> statusComCliente = Arrays.asList("Ocupado", "Reservado");
    
    // Status que exigem cliente
    private final List<String> statusExigeCliente = Arrays.asList("Ocupado");
    
    // Status que exigem datas
    private final List<String> statusExigeDatas = Arrays.asList("Ocupado");

    @FXML
    public void initialize() {
        inicializarTransicoesStatus();
        
        // Primeiro adicione todos os status possíveis
        comboStatus.getItems().addAll(
            "Disponível", "Ocupado", "Em limpeza", "Em manutenção", "Reservado"
        );
        
        comboTipo.getItems().addAll("Standard", "Luxo", "Suíte", "Suíte Presidencial", "Familiar");
        carregarClientes();
        configurarValidacoesEmTempoReal();
        configurarListenersLogicaNegocio();
        configurarCalculoAutomatico();
        configurarValidacoesStatus();
    }
    
    private void inicializarTransicoesStatus() {
        // Definir transições permitidas baseadas no status atual
        transicoesPermitidas.put("Disponível", Arrays.asList("Ocupado", "Reservado", "Em limpeza", "Em manutenção", "Disponível"));
        transicoesPermitidas.put("Ocupado", Arrays.asList("Disponível", "Em limpeza", "Em manutenção", "Ocupado"));
        transicoesPermitidas.put("Reservado", Arrays.asList("Ocupado", "Disponível", "Reservado"));
        transicoesPermitidas.put("Em limpeza", Arrays.asList("Disponível", "Em limpeza"));
        transicoesPermitidas.put("Em manutenção", Arrays.asList("Disponível", "Em manutenção"));
    }
    
    private void configurarValidacoesStatus() {
        // Informações sobre cada status
        Map<String, String> infoStatus = new HashMap<>();
        infoStatus.put("Disponível", "Quarto disponível para reserva ou ocupação.");
        infoStatus.put("Ocupado", "Quarto ocupado por cliente. Requer datas de entrada/saída.");
        infoStatus.put("Reservado", "Quarto reservado para futuro. Pode ter cliente associado.");
        infoStatus.put("Em limpeza", "Quarto em processo de limpeza. Não pode ter cliente.");
        infoStatus.put("Em manutenção", "Quarto em manutenção. Não pode ter cliente.");
        
        comboStatus.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && lblStatusInfo != null) {
                lblStatusInfo.setText(infoStatus.get(newVal));
                
                // Aplicar estilo baseado no status
                switch (newVal) {
                    case "Disponível":
                        lblStatusInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        break;
                    case "Ocupado":
                        lblStatusInfo.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        break;
                    case "Reservado":
                        lblStatusInfo.setStyle("-fx-text-fill: #9b59b6; -fx-font-weight: bold;");
                        break;
                    case "Em limpeza":
                        lblStatusInfo.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                        break;
                    case "Em manutenção":
                        lblStatusInfo.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        break;
                }
            }
        });
    }
    
    private boolean transicaoStatusPermitida(String statusAtual, String novoStatus) {
        // Se é o mesmo status, sempre permitido
        if (statusAtual.equals(novoStatus)) {
            return true;
        }
        
        List<String> transicoes = transicoesPermitidas.get(statusAtual);
        return transicoes != null && transicoes.contains(novoStatus);
    }
    
    private boolean statusPermiteCliente(String status) {
        return statusComCliente.contains(status);
    }
    
    private boolean statusExigeCliente(String status) {
        return statusExigeCliente.contains(status);
    }
    
    private boolean statusExigeDatas(String status) {
        return statusExigeDatas.contains(status);
    }

    private void configurarCalculoAutomatico() {
        dateEntrada.valueProperty().addListener((obs, oldVal, newVal) -> calcularValorHospedagem());
        dateSaida.valueProperty().addListener((obs, oldVal, newVal) -> calcularValorHospedagem());
        txtPrecoDiaria.textProperty().addListener((obs, oldVal, newVal) -> calcularValorHospedagem());
    }
    
    private void calcularValorHospedagem() {
        try {
            LocalDate entrada = dateEntrada.getValue();
            LocalDate saida = dateSaida.getValue();
            String precoText = txtPrecoDiaria.getText();
            
            if (entrada != null && saida != null && precoText != null && !precoText.trim().isEmpty()) {
                if (saida.isAfter(entrada)) {
                    long dias = ChronoUnit.DAYS.between(entrada, saida);
                    // Usar parseDouble para converter o texto, tratando vírgulas
                    String precoLimpo = precoText.replace(",", ".");
                    double precoDiaria = Double.parseDouble(precoLimpo);
                    double valorTotal = dias * precoDiaria;
                    
                    if (lblDiasHospedagem != null) {
                        lblDiasHospedagem.setText(dias + " dias");
                    }
                    if (lblValorTotal != null) {
                        lblValorTotal.setText(String.format("R$ %.2f", valorTotal));
                    }
                } else {
                    if (lblDiasHospedagem != null) lblDiasHospedagem.setText("Datas inválidas");
                    if (lblValorTotal != null) lblValorTotal.setText("R$ 0,00");
                }
            } else {
                if (lblDiasHospedagem != null) lblDiasHospedagem.setText("");
                if (lblValorTotal != null) lblValorTotal.setText("R$ 0,00");
            }
        } catch (NumberFormatException e) {
            if (lblDiasHospedagem != null) lblDiasHospedagem.setText("");
            if (lblValorTotal != null) lblValorTotal.setText("R$ 0,00");
        }
    }

    public void setQuartoParaEditar(Quarto quarto) {
        this.quartoParaEditar = quarto;
        this.statusOriginal = quarto.getStatus();
        this.clienteOriginal = quarto.getCliente();
        preencherCamposComDados();
        validarLogicaNegocio();
        // Removido: atualizarPermissoesBaseadasNoStatus(); - isso estava causando problemas
    }
    
    // Método removido para evitar perda de status
    // private void atualizarPermissoesBaseadasNoStatus() {
    //     // Este método estava limpando as opções e causando problemas
    // }

    private void preencherCamposComDados() {
        if (quartoParaEditar != null) {
            txtNumero.setText(quartoParaEditar.getNumero());
            dateEntrada.setValue(quartoParaEditar.getDataEntrada());
            dateSaida.setValue(quartoParaEditar.getDataSaida());
            comboTipo.setValue(quartoParaEditar.getTipo());
            
            // CORREÇÃO IMPORTANTE: Garantir que o status atual esteja disponível
            String statusAtual = quartoParaEditar.getStatus();
            if (!comboStatus.getItems().contains(statusAtual)) {
                comboStatus.getItems().add(statusAtual);
            }
            comboStatus.setValue(statusAtual);
            
            comboCliente.setValue(quartoParaEditar.getCliente());
            
            // CORREÇÃO: Preencher o preço da diária corretamente
            if (quartoParaEditar.getPrecoDiaria() != null) {
                // Formatar para 2 casas decimais, usando ponto como separador
                String precoFormatado = String.format("%.2f", quartoParaEditar.getPrecoDiaria())
                    .replace(",", "."); // Garantir ponto como separador
                txtPrecoDiaria.setText(precoFormatado);
            } else {
                txtPrecoDiaria.setText("0.00");
            }
            
            txtObservacoes.setText(quartoParaEditar.getObservacoes());
            calcularValorHospedagem();
            
            // Atualizar a label de informações do status
            if (lblStatusInfo != null) {
                Map<String, String> infoStatus = new HashMap<>();
                infoStatus.put("Disponível", "Quarto disponível para reserva ou ocupação.");
                infoStatus.put("Ocupado", "Quarto ocupado por cliente. Requer datas de entrada/saída.");
                infoStatus.put("Reservado", "Quarto reservado para futuro. Pode ter cliente associado.");
                infoStatus.put("Em limpeza", "Quarto em processo de limpeza. Não pode ter cliente.");
                infoStatus.put("Em manutenção", "Quarto em manutenção. Não pode ter cliente.");
                
                String info = infoStatus.get(statusAtual);
                if (info != null) {
                    lblStatusInfo.setText(info);
                    
                    // Aplicar estilo baseado no status
                    switch (statusAtual) {
                        case "Disponível":
                            lblStatusInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            break;
                        case "Ocupado":
                            lblStatusInfo.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            break;
                        case "Reservado":
                            lblStatusInfo.setStyle("-fx-text-fill: #9b59b6; -fx-font-weight: bold;");
                            break;
                        case "Em limpeza":
                            lblStatusInfo.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                            break;
                        case "Em manutenção":
                            lblStatusInfo.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                            break;
                    }
                }
            }
        }
    }

    private void carregarClientes() {
        try {
            DAO<Cliente> dao = new DAO<>(Cliente.class);
            List<Cliente> clientes = dao.obterTodos(100, 0);
            comboCliente.getItems().addAll(clientes);
            comboCliente.getItems().add(0, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarValidacoesEmTempoReal() {
        // Validação mais flexível para o preço - aceita números, ponto e vírgula
        txtPrecoDiaria.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                // Permitir números, ponto e vírgula
                String padrao = "^[0-9]*[.,]?[0-9]*$";
                if (!newValue.matches(padrao)) {
                    // Se não bate com o padrão, restaurar valor antigo
                    txtPrecoDiaria.setText(oldValue);
                }
            }
        });
    }

    private void configurarListenersLogicaNegocio() {
        // Listener para seleção de cliente
        comboCliente.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Validar se cliente já está hospedado (apenas se o quarto estiver ocupado)
                String status = comboStatus.getValue();
                if ("Ocupado".equals(status) && clienteJaHospedado(newValue)) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Cliente Já Hospedado");
                    alerta.setHeaderText("Atenção");
                    alerta.setContentText("Este cliente já está hospedado em outro quarto.\n" +
                                        "Não é possível hospedar o mesmo cliente em múltiplos quartos simultaneamente.");
                    alerta.showAndWait();
                    comboCliente.setValue(oldValue);
                    return;
                }
                
                // Se tem cliente, status deve ser "Ocupado" ou "Reservado"
                if (!statusPermiteCliente(comboStatus.getValue())) {
                    comboStatus.setValue("Ocupado");
                }
                
                // Configurar datas padrão se não houver
                if (dateEntrada.getValue() == null) {
                    dateEntrada.setValue(LocalDate.now());
                }
                if (dateSaida.getValue() == null) {
                    dateSaida.setValue(LocalDate.now().plusDays(1));
                }
            } else {
                // Se removeu cliente, não pode estar em status que exige cliente
                if (statusExigeCliente(comboStatus.getValue())) {
                    comboStatus.setValue("Disponível");
                    dateEntrada.setValue(null);
                    dateSaida.setValue(null);
                }
            }
            validarLogicaNegocio();
            calcularValorHospedagem();
        });

        // Listener para mudança de status
        comboStatus.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Validar transição de status
                if (!transicaoStatusPermitida(statusOriginal, newValue)) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING); // Mudei para WARNING em vez de ERROR
                    alerta.setTitle("Transição de Status");
                    alerta.setHeaderText("Atenção");
                    alerta.setContentText(String.format(
                        "Mudar de '%s' para '%s' pode não ser uma transição comum.\n\n" +
                        "Status válidos: %s\n\n" +
                        "Deseja continuar mesmo assim?",
                        statusOriginal,
                        newValue,
                        String.join(", ", transicoesPermitidas.get(statusOriginal))
                    ));
                    
                    // Adiciona botões personalizados
                    alerta.getButtonTypes().clear();
                    alerta.getButtonTypes().addAll(
                        javafx.scene.control.ButtonType.YES,
                        javafx.scene.control.ButtonType.NO
                    );
                    
                    alerta.showAndWait().ifPresent(resposta -> {
                        if (resposta == javafx.scene.control.ButtonType.NO) {
                            comboStatus.setValue(oldValue);
                            return;
                        }
                    });
                }
                
                // Se mudou para status que não permite cliente, remover cliente
                if (!statusPermiteCliente(newValue)) {
                    comboCliente.setValue(null);
                    dateEntrada.setValue(null);
                    dateSaida.setValue(null);
                }
                
                // Se mudou para status que exige cliente, verificar se tem cliente
                
                // Se mudou para status que não exige datas, limpar datas
                if (!statusExigeDatas(newValue)) {
                    dateEntrada.setValue(null);
                    dateSaida.setValue(null);
                }
            }
            validarLogicaNegocio();
            calcularValorHospedagem();
        });

        // Listeners para validação de datas - REMOVIDA VALIDAÇÃO DE DATAS PASSADAS
        dateEntrada.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // REMOVIDO: Não permitir entrada no passado
                // Isso estava causando avisos desnecessários ao editar quartos antigos
                
                // Ajustar saída se necessário
                if (dateSaida.getValue() != null && !dateSaida.getValue().isAfter(newValue)) {
                    dateSaida.setValue(newValue.plusDays(1));
                }
            }
            validarLogicaNegocio();
            calcularValorHospedagem();
        });

        dateSaida.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && dateEntrada.getValue() != null) {
                if (!newValue.isAfter(dateEntrada.getValue())) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING); // Mudei para WARNING
                    alerta.setTitle("Atenção");
                    alerta.setHeaderText("Data de saída anterior à entrada");
                    alerta.setContentText("A data de saída deve ser posterior à data de entrada.\n" +
                                         "A data de saída foi ajustada automaticamente.");
                    alerta.showAndWait();
                    dateSaida.setValue(dateEntrada.getValue().plusDays(1));
                }
            }
            validarLogicaNegocio();
            calcularValorHospedagem();
        });
    }
    
    private boolean clienteJaHospedado(Cliente cliente) {
        if (cliente == null || quartoParaEditar == null) return false;
        
        try {
            DAO<Quarto> dao = new DAO<>(Quarto.class);
            String jpql = "SELECT q FROM Quarto q WHERE q.cliente.id = :clienteId " +
                         "AND q.status = 'Ocupado' " +
                         "AND q.id != :quartoId";
            List<Quarto> quartosOcupados = dao.consultar(jpql, cliente.getId(), quartoParaEditar.getId());
            
            return !quartosOcupados.isEmpty();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void validarLogicaNegocio() {
        String status = comboStatus.getValue();
        Cliente cliente = comboCliente.getValue();
        LocalDate entrada = dateEntrada.getValue();
        LocalDate saida = dateSaida.getValue();

        // 🔴 REGRA 1: Status que não permite cliente não pode ter cliente
        if (!statusPermiteCliente(status) && cliente != null) {
            colocarBordaVermelha(comboCliente);
            comboCliente.setTooltip(new Tooltip("Este status não permite cliente"));
        } else if (statusPermiteCliente(status) && cliente != null) {
            colocarBordaVerde(comboCliente);
            comboCliente.setTooltip(null);
        }

        // 🔴 REGRA 2: Status que exige cliente deve ter cliente
        if (statusExigeCliente(status) && cliente == null) {
            colocarBordaVermelha(comboStatus);
            comboStatus.setTooltip(new Tooltip("Este status exige um cliente"));
        } else if (statusExigeCliente(status) && cliente != null) {
            colocarBordaVerde(comboStatus);
            comboStatus.setTooltip(null);
        }

        // 🔴 REGRA 3: Status que exige datas deve ter datas válidas
        if (statusExigeDatas(status)) {
            if (entrada == null) {
                colocarBordaVermelha(dateEntrada);
                dateEntrada.setTooltip(new Tooltip("Data de entrada obrigatória"));
            } else {
                colocarBordaVerde(dateEntrada);
                dateEntrada.setTooltip(null);
            }
            
            if (saida == null) {
                colocarBordaVermelha(dateSaida);
                dateSaida.setTooltip(new Tooltip("Data de saída obrigatória"));
            } else if (entrada != null && !saida.isAfter(entrada)) {
                colocarBordaVermelha(dateSaida);
                dateSaida.setTooltip(new Tooltip("Saída deve ser após entrada"));
            } else {
                colocarBordaVerde(dateSaida);
                dateSaida.setTooltip(null);
            }
        } else {
            // Status que não exige datas não deve ter datas
            if (entrada != null || saida != null) {
                if (entrada != null) {
                    colocarBordaVermelha(dateEntrada);
                    dateEntrada.setTooltip(new Tooltip("Este status não deve ter data de entrada"));
                }
                if (saida != null) {
                    colocarBordaVermelha(dateSaida);
                    dateSaida.setTooltip(new Tooltip("Este status não deve ter data de saída"));
                }
            }
        }

        // 🔴 REGRA 4: Quarto com cliente não pode estar disponível/em manutenção
        if (cliente != null && ("Disponível".equals(status) || "Em manutenção".equals(status) || "Em limpeza".equals(status))) {
            colocarBordaVermelha(comboStatus);
            comboStatus.setTooltip(new Tooltip("Quarto com cliente não pode estar " + status.toLowerCase()));
        }
    }

    private void limparEstiloErro() {
        Control[] campos = {txtNumero, comboTipo, comboStatus, comboCliente, dateEntrada, dateSaida, txtPrecoDiaria};
        for (Control campo : campos) {
            campo.setStyle("");
            if (campo instanceof ComboBox) {
                ((ComboBox<?>) campo).setTooltip(null);
            }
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

    private boolean validarCampos() {
        limparEstiloErro();
        boolean valido = true;
        StringBuilder erros = new StringBuilder();

        // 🔴 Número (obrigatório)
        if (txtNumero.getText() == null || txtNumero.getText().trim().isEmpty()) {
            colocarBordaVermelha(txtNumero);
            valido = false;
            erros.append("• Número do quarto é obrigatório\n");
        } else {
            colocarBordaVerde(txtNumero);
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
        String status = comboStatus.getValue();
        if (status == null) {
            colocarBordaVermelha(comboStatus);
            valido = false;
            erros.append("• Status do quarto é obrigatório\n");
        } else {
            // Validar transição de status (mas não bloquear, apenas avisar)
            if (!transicaoStatusPermitida(statusOriginal, status)) {
                colocarBordaAmarela(comboStatus); // Amarelo em vez de vermelho
                erros.append(String.format(
                    "• Aviso: Mudança de '%s' para '%s' não é uma transição comum\n",
                    statusOriginal, status
                ));
                // Não marca como inválido, apenas adiciona aviso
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
                // Substituir vírgula por ponto para parsing
                String precoLimpo = precoText.replace(",", ".");
                double preco = Double.parseDouble(precoLimpo);
                if (preco < 0) {
                    colocarBordaVermelha(txtPrecoDiaria);
                    valido = false;
                    erros.append("• Preço não pode ser negativo\n");
                } else if (preco < 50) {
                    colocarBordaAmarela(txtPrecoDiaria);
                    erros.append("• Aviso: Preço muito baixo para um quarto de hotel\n");
                } else if (preco > 5000) {
                    colocarBordaAmarela(txtPrecoDiaria);
                    erros.append("• Aviso: Preço muito alto. Verifique se está correto\n");
                } else {
                    colocarBordaVerde(txtPrecoDiaria);
                }
            } catch (NumberFormatException e) {
                colocarBordaVermelha(txtPrecoDiaria);
                valido = false;
                erros.append("• Preço deve ser um número válido\n");
            }
        }

        // 🔴 Validações de negócio
        Cliente cliente = comboCliente.getValue();
        LocalDate entrada = dateEntrada.getValue();
        LocalDate saida = dateSaida.getValue();

        // Regra 1: Status "Ocupado" exige cliente
        if ("Ocupado".equals(status) && cliente == null) {
            colocarBordaVermelha(comboCliente);
            valido = false;
            erros.append("• Quarto ocupado deve ter um cliente\n");
        }

        // Regra 2: Status "Ocupado" exige datas válidas
        if ("Ocupado".equals(status)) {
            if (entrada == null) {
                colocarBordaVermelha(dateEntrada);
                valido = false;
                erros.append("• Quarto ocupado deve ter data de entrada\n");
            }
            if (saida == null) {
                colocarBordaVermelha(dateSaida);
                valido = false;
                erros.append("• Quarto ocupado deve ter data de saída\n");
            }
            if (entrada != null && saida != null && !saida.isAfter(entrada)) {
                colocarBordaVermelha(dateSaida);
                valido = false;
                erros.append("• Data de saída deve ser posterior à data de entrada\n");
            }
        }

        // Regra 3: Status que não permite cliente não pode ter cliente
        if (!statusPermiteCliente(status) && cliente != null) {
            colocarBordaVermelha(comboCliente);
            valido = false;
            erros.append("• Quarto " + status.toLowerCase() + " não pode ter cliente\n");
        }

        // Regra 4: Status que não exige datas não deve ter datas
        if (!statusExigeDatas(status) && (entrada != null || saida != null)) {
            if (entrada != null) colocarBordaVermelha(dateEntrada);
            if (saida != null) colocarBordaVermelha(dateSaida);
            valido = false;
            erros.append("• Quarto " + status.toLowerCase() + " não deve ter datas\n");
        }

        // Regra 5: Cliente não pode estar hospedado em outro quarto (apenas se status for "Ocupado")
        if (cliente != null && "Ocupado".equals(status)) {
            if (clienteJaHospedado(cliente)) {
                colocarBordaVermelha(comboCliente);
                valido = false;
                erros.append("• Este cliente já está hospedado em outro quarto\n");
            }
        }

        // Mostrar erros
        if (!valido) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Regras de Negócio");
            alerta.setHeaderText("Corrija as inconsistências:");
            alerta.setContentText(erros.toString());
            alerta.showAndWait();
        } else if (erros.length() > 0) {
            // Mostra apenas avisos (não erros)
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Avisos");
            alerta.setHeaderText("Atenção:");
            alerta.setContentText(erros.toString());
            alerta.showAndWait();
        }

        return valido;
    }

    @FXML
    private void atualizarQuarto() {
        try {
            if (!validarCampos()) {
                return;
            }

            // Validar transição de status (apenas aviso, não bloqueia)
            String novoStatus = comboStatus.getValue();
            if (!transicaoStatusPermitida(statusOriginal, novoStatus)) {
                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmar Mudança de Status");
                confirmacao.setHeaderText("Atenção: Transição não usual");
                confirmacao.setContentText(String.format(
                    "Você está mudando o status de '%s' para '%s'.\n" +
                    "Esta não é uma transição comum.\n\n" +
                    "Status válidos normalmente: %s\n\n" +
                    "Deseja continuar mesmo assim?",
                    statusOriginal,
                    novoStatus,
                    String.join(", ", transicoesPermitidas.get(statusOriginal))
                ));
                
                if (confirmacao.showAndWait().orElse(null) != javafx.scene.control.ButtonType.OK) {
                    return;
                }
            }

            // Verificar checkout (remoção de cliente de quarto ocupado)
            if (clienteOriginal != null && comboCliente.getValue() == null && "Ocupado".equals(statusOriginal)) {
                Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacao.setTitle("Confirmar Checkout");
                confirmacao.setHeaderText("Checkout do Cliente");
                confirmacao.setContentText(String.format(
                    "Tem certeza que deseja fazer checkout do cliente %s?\n" +
                    "Isso irá liberar o quarto %s.",
                    clienteOriginal.getNome(),
                    quartoParaEditar.getNumero()
                ));
                
                if (confirmacao.showAndWait().orElse(null) != javafx.scene.control.ButtonType.OK) {
                    return;
                }
                
                // Registrar checkout nas observações
                String observacaoAtual = quartoParaEditar.getObservacoes() != null ? 
                    quartoParaEditar.getObservacoes() : "";
                String novaObservacao = observacaoAtual + 
                    String.format("\n[CHECKOUT] %s - Cliente %s saiu em %s", 
                                LocalDate.now(),
                                clienteOriginal.getNome(), 
                                LocalDate.now());
                quartoParaEditar.setObservacoes(novaObservacao.trim());
            }

            // Atualizar dados do quarto
            quartoParaEditar.setNumero(txtNumero.getText().trim());
            quartoParaEditar.setDataEntrada(dateEntrada.getValue());
            quartoParaEditar.setDataSaida(dateSaida.getValue());
            quartoParaEditar.setTipo(comboTipo.getValue());
            quartoParaEditar.setStatus(novoStatus);
            quartoParaEditar.setCliente(comboCliente.getValue());
            
            // CORREÇÃO AQUI: Salvar o preço da diária corretamente
            try {
                String precoText = txtPrecoDiaria.getText().trim();
                if (!precoText.isEmpty()) {
                    // Substituir vírgula por ponto para parsing
                    String precoLimpo = precoText.replace(",", ".");
                    quartoParaEditar.setPrecoDiaria(Double.parseDouble(precoLimpo));
                } else {
                    quartoParaEditar.setPrecoDiaria(0.0);
                }
            } catch (NumberFormatException e) {
                quartoParaEditar.setPrecoDiaria(0.0);
            }
            
            // Atualizar observações
            String obs = txtObservacoes.getText();
            quartoParaEditar.setObservacoes(obs != null ? obs.trim() : null);

            // Salvar no banco
            new DAO<>(Quarto.class).atualizarTransacional(quartoParaEditar);

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Quarto Atualizado");
            alerta.setHeaderText("Sucesso!");
            alerta.setContentText("Quarto atualizado com sucesso!");
            alerta.showAndWait();

            voltarParaLista();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro");
            alerta.setHeaderText("Falha ao atualizar quarto");
            alerta.setContentText("Erro: " + e.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void removerClienteDoQuarto() {
        comboCliente.setValue(null);
        dateEntrada.setValue(null);
        dateSaida.setValue(null);
        
        // Se estava ocupado, mudar para disponível
        if ("Ocupado".equals(comboStatus.getValue())) {
            comboStatus.setValue("Disponível");
        }
        
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Cliente Removido");
        alerta.setHeaderText("Cliente removido do quarto");
        alerta.setContentText("Datas de entrada e saída também foram limpas.");
        alerta.showAndWait();
        
        validarLogicaNegocio();
    }

    @FXML
    private void voltarParaLista() {
        try {
            Stage stage = (Stage) txtNumero.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void limparCampos() {
        preencherCamposComDados();
        validarLogicaNegocio();
    }
}