package crud_boasvindas;

import java.util.List;
import java.util.stream.Collectors;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import model.Cliente;
import model.Quarto;
import model.Usuario;
import tela_main_controller.MainLayoutController;

public class BoasVindasController {

    @FXML private Label labelQuartosDisponiveis;
    @FXML private Label labelTotalClientes;
    @FXML private Label labelTaxaOcupacao;
    @FXML private Label labelUsuario;
    @FXML private Label labelCargo;
    @FXML private Label labelPermissoes;

    private Usuario usuarioLogado;

    @FXML
    public void initialize() {
        carregarDados();
    }

    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
        atualizarInformacoesUsuario();
    }

    private void atualizarInformacoesUsuario() {
        if (usuarioLogado != null) {
            labelUsuario.setText(usuarioLogado.getUsername());
            labelCargo.setText(usuarioLogado.getCargo());
            
            // Formatar permissões para exibição
            String permissoes = usuarioLogado.getPermissoes();
            if (permissoes != null) {
                String permissoesFormatadas = permissoes.replace(",", ", ")
                        .replace(":READ", " (Leitura)")
                        .replace(":WRITE", " (Escrita)");
                labelPermissoes.setText(permissoesFormatadas);
            }
        }
    }

    private void carregarDados() {
        try {
            // Carregar dados dos quartos
            DAO<Quarto> daoQuarto = new DAO<>(Quarto.class);
            List<Quarto> quartos = daoQuarto.obterTodos(1000, 0);
            
            long quartosDisponiveis = quartos.stream()
                    .filter(q -> "Disponível".equals(q.getStatus()))
                    .count();
            
            labelQuartosDisponiveis.setText(String.valueOf(quartosDisponiveis));

            // Carregar dados dos clientes
            DAO<Cliente> daoCliente = new DAO<>(Cliente.class);
            List<Cliente> clientes = daoCliente.obterTodos(1000, 0);
            labelTotalClientes.setText(String.valueOf(clientes.size()));

            // Calcular taxa de ocupação
            long quartosOcupados = quartos.stream()
                    .filter(q -> "Ocupado".equals(q.getStatus()) || "Reservado".equals(q.getStatus()))
                    .count();
            
            double taxaOcupacao = quartos.size() > 0 ? 
                (double) quartosOcupados / quartos.size() * 100 : 0;
            
            labelTaxaOcupacao.setText(String.format("%.1f%%", taxaOcupacao));

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar dados: " + e.getMessage());
        }
    }

    @FXML
    private void visualizarQuartos() {
        try {
            if (usuarioLogado != null && usuarioLogado.temPermissao("QUARTOS", "READ")) {
                Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaListaQuarto.fxml"));
                StackPane painel = (StackPane) labelUsuario.getScene().lookup("#painelConteudo");
                painel.getChildren().setAll(tela);
            } else {
                mostrarAlertaSemPermissao();
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar lista de quartos: " + e.getMessage());
        }
    }

    @FXML
    private void visualizarClientes() {
        try {
            if (usuarioLogado != null && usuarioLogado.temPermissao("CLIENTES", "READ")) {
                Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaListaCliente.fxml"));
                StackPane painel = (StackPane) labelUsuario.getScene().lookup("#painelConteudo");
                painel.getChildren().setAll(tela);
            } else {
                mostrarAlertaSemPermissao();
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar lista de clientes: " + e.getMessage());
        }
    }

    @FXML
    private void abrirDashboard() {
        try {
            if (usuarioLogado != null && usuarioLogado.temPermissao("DASHBOARD", "READ")) {
                Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaDashboard.fxml"));
                StackPane painel = (StackPane) labelUsuario.getScene().lookup("#painelConteudo");
                painel.getChildren().setAll(tela);
            } else {
                mostrarAlertaSemPermissao();
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar dashboard: " + e.getMessage());
        }
    }

    private void mostrarAlertaSemPermissao() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Permissão Negada");
        alert.setHeaderText("Você não tem permissão para acessar esta funcionalidade.");
        alert.setContentText("Entre em contato com o administrador do sistema para solicitar acesso.");
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}