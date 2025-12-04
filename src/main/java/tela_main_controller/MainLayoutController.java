package tela_main_controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import crud_boasvindas.BoasVindasController;
import crud_cliente.ClientListController;
import crud_quarto.QuartoListController;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import model.Usuario;

public class MainLayoutController {

	@FXML
	private Label labelRelogio;

	@FXML
	private StackPane painelConteudo;

	@FXML
	private Button btnUsuarios;

	@FXML
	private Button btnDashboard;

	@FXML
	private Button btnClientes;

	@FXML
	private Button btnQuartos;

	@FXML
	private Button btnCadastrarQuarto;

	@FXML
	private Label labelUsuarioLogado;

	private Usuario usuarioLogado;
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM, HH:mm", Locale.forLanguageTag("pt-BR"));

	@FXML
	public void initialize() {
		iniciarRelogio();
		System.out.println("MainLayoutController inicializado - Botões injetados:");
		System.out.println("btnDashboard: " + (btnDashboard != null));
		System.out.println("btnClientes: " + (btnClientes != null));
		System.out.println("btnQuartos: " + (btnQuartos != null));
		System.out.println("btnCadastrarQuarto: " + (btnCadastrarQuarto != null));
		System.out.println("btnUsuarios: " + (btnUsuarios != null));
	}

	public void setUsuarioLogado(Usuario usuario) {
		this.usuarioLogado = usuario;
		System.out.println("Usuário logado definido: " + (usuario != null ? usuario.getUsername() : "null"));
		aplicarPermissoes();
		atualizarLabelUsuario();
		abrirTelaInicial();
	}

	private void atualizarLabelUsuario() {
		if (usuarioLogado != null && labelUsuarioLogado != null) {
			labelUsuarioLogado.setText(usuarioLogado.getUsername() + " (" + usuarioLogado.getCargo() + ")");
		}
	}

	private void abrirTelaInicial() {
		if (usuarioLogado != null && usuarioLogado.temPermissao("DASHBOARD", "READ")) {
			abrirDashboard();
		} else {
			abrirBoasVindas();
		}
	}

	private void aplicarPermissoes() {
		if (usuarioLogado == null) {
			System.out.println("Usuário logado é null - não é possível aplicar permissões");
			return;
		}

		System.out.println("Aplicando permissões para: " + usuarioLogado.getUsername());
		aplicarPermissoesMenu();
	}

	private void aplicarPermissoesMenu() {
		// Verificar se os botões foram injetados antes de usá-los
		if (btnDashboard != null) {
			btnDashboard.setVisible(usuarioLogado.temPermissao("DASHBOARD", "READ"));
			System.out.println("Dashboard visível: " + btnDashboard.isVisible());
		} else {
			System.out.println("btnDashboard é null - não foi possível aplicar permissão");
		}

		// Clientes
		boolean podeVerClientes = usuarioLogado.temPermissao("CLIENTES", "READ");
		if (btnClientes != null) {
			btnClientes.setVisible(podeVerClientes);
			System.out.println("Clientes visível: " + btnClientes.isVisible());
		} else {
			System.out.println("btnClientes é null - não foi possível aplicar permissão");
		}

		// Quartos
		boolean podeVerQuartos = usuarioLogado.temPermissao("QUARTOS", "READ");
		boolean podeEscreverQuartos = usuarioLogado.temPermissao("QUARTOS", "WRITE");
		
		if (btnQuartos != null) {
			btnQuartos.setVisible(podeVerQuartos);
			System.out.println("Quartos visível: " + btnQuartos.isVisible());
		} else {
			System.out.println("btnQuartos é null - não foi possível aplicar permissão");
		}
		
		if (btnCadastrarQuarto != null) {
			btnCadastrarQuarto.setVisible(podeEscreverQuartos);
			System.out.println("Cadastrar Quarto visível: " + btnCadastrarQuarto.isVisible());
		} else {
			System.out.println("btnCadastrarQuarto é null - não foi possível aplicar permissão");
		}

		// Usuários (somente ADMIN)
		boolean podeGerenciarUsuarios = usuarioLogado.temPermissao("USUARIOS", "READ") && 
									   usuarioLogado.temPermissao("USUARIOS", "WRITE");
		if (btnUsuarios != null) {
			btnUsuarios.setVisible(podeGerenciarUsuarios);
			System.out.println("Usuários visível: " + btnUsuarios.isVisible());
		} else {
			System.out.println("btnUsuarios é null - não foi possível aplicar permissão");
		}
	}

	private void iniciarRelogio() {
	    Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0), e -> {
	        LocalDateTime agora = LocalDateTime.now();
	        String textoFormatado = formatter.format(agora);
	        String textoComMesMaiusculo = capitalizarMes(textoFormatado);
	        if (labelRelogio != null) {
	        	labelRelogio.setText(textoComMesMaiusculo);
	        }
	    }), new KeyFrame(Duration.seconds(60)));
	    timeline.setCycleCount(Animation.INDEFINITE);
	    timeline.play();
	}

	private String capitalizarMes(String texto) {
		if (texto == null || texto.isEmpty())
			return texto;

		String[] partes = texto.split(" ");
		if (partes.length < 2)
			return texto;

		String mes = partes[1].replace(",", "");
		mes = mes.substring(0, 1).toUpperCase() + mes.substring(1);

		int indexVirgula = texto.indexOf(",");
		String resto = indexVirgula != -1 ? texto.substring(indexVirgula) : "";

		return partes[0] + " " + mes + resto;
	}

	public void abrirDashboard() {
		if (usuarioLogado != null && usuarioLogado.temPermissao("DASHBOARD", "READ")) {
			carregarTela("/telas/view/TelaDashboard.fxml");
		} else {
			mostrarAlertaSemPermissao();
		}
	}

	public void abrirBoasVindas() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaBoasVindas.fxml"));
			Node tela = loader.load();
			
			BoasVindasController controller = loader.getController();
			controller.setUsuarioLogado(usuarioLogado);
			
			if (painelConteudo != null) {
				tela.setOpacity(0);
				painelConteudo.getChildren().setAll(tela);

				FadeTransition fade = new FadeTransition(Duration.millis(900), tela);
				fade.setFromValue(0);
				fade.setToValue(1);
				fade.play();
			}
		} catch (IOException e) {
			e.printStackTrace();
			System.err.println("Erro ao carregar TelaBoasVindas: " + e.getMessage());
		}
	}

	public void abrirListaClientes() {
		if (usuarioLogado != null && usuarioLogado.temPermissao("CLIENTES", "READ")) {
			carregarTelaComUsuario("/telas/view/TelaListaCliente.fxml");
		} else {
			mostrarAlertaSemPermissao();
		}
	}

	public void abrirListaQuartos() {
		if (usuarioLogado != null && usuarioLogado.temPermissao("QUARTOS", "READ")) {
			carregarTelaComUsuario("/telas/view/TelaListaQuarto.fxml");
		} else {
			mostrarAlertaSemPermissao();
		}
	}

	public void abrirCadastroQuarto() {
		if (usuarioLogado != null && usuarioLogado.temPermissao("QUARTOS", "WRITE")) {
			carregarTela("/telas/view/TelaCadastroQuarto.fxml");
		} else {
			mostrarAlertaSemPermissao();
		}
	}

	public void abrirListaUsuarios() {
		if (usuarioLogado != null && 
			usuarioLogado.temPermissao("USUARIOS", "READ") && 
			usuarioLogado.temPermissao("USUARIOS", "WRITE")) {
			carregarTela("/telas/view/TelaListaUsuario.fxml");
		} else {
			mostrarAlertaSemPermissao();
		}
	}
	
	public Usuario getUsuarioLogado() {
		return usuarioLogado;
	}

	private void mostrarAlertaSemPermissao() {
		javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
		alert.setTitle("Permissão Negada");
		alert.setHeaderText("Você não tem permissão para executar esta ação.");
		alert.setContentText("Entre em contato com o administrador do sistema.");
		alert.showAndWait();
	}

	// Método genérico para carregar telas que não precisam de referência do mainController
	private void carregarTela(String caminho) {
		try {
			Node tela = FXMLLoader.load(getClass().getResource(caminho));
			if (painelConteudo != null) {
				tela.setOpacity(0);
				painelConteudo.getChildren().setAll(tela);

				FadeTransition fade = new FadeTransition(Duration.millis(900), tela);
				fade.setFromValue(0);
				fade.setToValue(1);
				fade.play();
			}
		} catch (IOException e) {
			e.printStackTrace();
			System.err.println("Erro ao carregar tela " + caminho + ": " + e.getMessage());
		}
	}

	// Método para carregar telas que precisam da referência do mainController (como listas)
	private void carregarTelaComUsuario(String caminho) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(caminho));
			Node tela = loader.load();
			
			// Passar a referência do mainController para os controllers de lista
			Object controller = loader.getController();
			if (controller instanceof ClientListController) {
				((ClientListController) controller).setMainController(this);
			} else if (controller instanceof QuartoListController) {
				((QuartoListController) controller).setMainController(this);
			}
			
			if (painelConteudo != null) {
				tela.setOpacity(0);
				painelConteudo.getChildren().setAll(tela);

				FadeTransition fade = new FadeTransition(Duration.millis(900), tela);
				fade.setFromValue(0);
				fade.setToValue(1);
				fade.play();
			}
		} catch (IOException e) {
			e.printStackTrace();
			System.err.println("Erro ao carregar tela com usuário " + caminho + ": " + e.getMessage());
		}
	}

	@FXML
	private void sair() {
		Platform.exit();
	}
}