package crud_dashboard;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import dao.DAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Cliente;
import model.Quarto;

public class DashboardController {

    // 🏨 Visão Geral do Hotel
    @FXML private Label labelTotalQuartos;
    @FXML private Label labelQuartosDisponiveis;
    @FXML private Label labelQuartosOcupados;
    @FXML private Label labelQuartosManutencao;
    @FXML private Label labelQuartosReservados;
    @FXML private Label labelTaxaOcupacao;
    @FXML private Label labelTotalClientes;
    @FXML private Label labelClientesHospedados;

    // 📊 Indicadores Financeiros
    @FXML private Label labelReceitaMes;
    @FXML private Label labelReceitaAno;
    @FXML private Label labelMediaDiaria;
    @FXML private Label labelPrevisaoFaturamento;

    // ⚠️ Quartos em Manutenção
    @FXML private TableView<Quarto> tableQuartosManutencao;
    @FXML private TableColumn<Quarto, String> colNumeroManutencao;
    @FXML private TableColumn<Quarto, String> colTipoManutencao;

    // 📈 Gráficos
    @FXML private BarChart<String, Number> barChartStatus;
    @FXML private PieChart pieChartTipos;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    private DAO<Quarto> daoQuarto;
    private DAO<Cliente> daoCliente;

    @FXML
    public void initialize() {
        daoQuarto = new DAO<>(Quarto.class);
        daoCliente = new DAO<>(Cliente.class);

        carregarDadosVisaoGeral();
        carregarDadosFinanceiros();
        carregarQuartosManutencao();
        configurarGraficos();
    }

    private void configurarGraficos() {
        barChartStatus.setStyle("-fx-background-color: transparent;");
        pieChartTipos.setStyle("-fx-background-color: transparent;");
        barChartStatus.setLegendVisible(false);
    }

    private void carregarDadosVisaoGeral() {
        List<Quarto> quartos = daoQuarto.obterTodos(1000, 0);
        List<Cliente> clientes = daoCliente.obterTodos(1000, 0);
        
        int totalQuartos = quartos.size();
        long disponiveis = quartos.stream().filter(q -> "Disponível".equals(q.getStatus())).count();
        long ocupados = quartos.stream().filter(q -> "Ocupado".equals(q.getStatus())).count();
        long manutencao = quartos.stream().filter(q -> "Em manutenção".equals(q.getStatus())).count();
        long reservados = quartos.stream().filter(q -> "Reservado".equals(q.getStatus())).count();
        
        double taxaOcupacao = totalQuartos > 0 ? 
            (double) (ocupados + reservados) / totalQuartos * 100 : 0;

        long clientesHospedados = quartos.stream()
                .filter(q -> q.getCliente() != null && "Ocupado".equals(q.getStatus()))
                .map(Quarto::getCliente)
                .distinct()
                .count();

        labelTotalQuartos.setText(String.valueOf(totalQuartos));
        labelQuartosDisponiveis.setText(String.valueOf(disponiveis));
        labelQuartosOcupados.setText(String.valueOf(ocupados));
        labelQuartosManutencao.setText(String.valueOf(manutencao));
        labelQuartosReservados.setText(String.valueOf(reservados));
        labelTaxaOcupacao.setText(String.format("%.1f%%", taxaOcupacao));
        labelTotalClientes.setText(String.valueOf(clientes.size()));
        labelClientesHospedados.setText(String.valueOf(clientesHospedados));

        carregarGraficoStatus(quartos);
        carregarGraficoTipos(quartos);
    }

    private void carregarGraficoStatus(List<Quarto> quartos) {
        barChartStatus.getData().clear();

        Map<String, Long> statusCount = quartos.stream()
            .collect(Collectors.groupingBy(Quarto::getStatus, Collectors.counting()));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        
        statusCount.forEach((status, count) -> {
            series.getData().add(new XYChart.Data<>(status, count));
        });

        barChartStatus.getData().add(series);

        for (XYChart.Data<String, Number> data : series.getData()) {
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    String status = data.getXValue();
                    String color = getCorStatus(status);
                    newNode.setStyle("-fx-bar-fill: " + color + ";");
                }
            });
        }
    }

    private void carregarGraficoTipos(List<Quarto> quartos) {
        pieChartTipos.getData().clear();

        Map<String, Long> tipoCount = quartos.stream()
            .collect(Collectors.groupingBy(Quarto::getTipo, Collectors.counting()));

        tipoCount.forEach((tipo, count) -> {
            PieChart.Data slice = new PieChart.Data(tipo + " (" + count + ")", count);
            pieChartTipos.getData().add(slice);
        });

        String[] cores = {"#3498db", "#2ecc71", "#e74c3c", "#f39c12", "#9b59b6", "#1abc9c"};
        int i = 0;
        for (PieChart.Data data : pieChartTipos.getData()) {
            data.getNode().setStyle("-fx-pie-color: " + cores[i % cores.length] + ";");
            i++;
        }
    }

    private String getCorStatus(String status) {
        switch (status) {
            case "Disponível": return "#27ae60";
            case "Ocupado": return "#e74c3c";
            case "Reservado": return "#9b59b6";
            case "Em manutenção": return "#e67e22";
            case "Em limpeza": return "#3498db";
            default: return "#95a5a6";
        }
    }

    private void carregarDadosFinanceiros() {
        List<Quarto> quartos = daoQuarto.obterTodos(1000, 0);
        LocalDate hoje = LocalDate.now();
        
        double receitaMes = calcularReceitaMes(quartos, hoje);
        double receitaAno = calcularReceitaAno(quartos, hoje);
        double mediaDiaria = calcularMediaDiaria(quartos);
        double previsaoFaturamento = calcularPrevisaoFaturamento(quartos, receitaMes, hoje);

        labelReceitaMes.setText(String.format("R$ %.2f", receitaMes));
        labelReceitaAno.setText(String.format("R$ %.2f", receitaAno));
        labelMediaDiaria.setText(String.format("R$ %.2f", mediaDiaria));
        labelPrevisaoFaturamento.setText(String.format("R$ %.2f", previsaoFaturamento));
    }

    private double calcularReceitaMes(List<Quarto> quartos, LocalDate hoje) {
        double receitaMes = 0.0;
        YearMonth mesAtual = YearMonth.from(hoje);
        LocalDate inicioMes = mesAtual.atDay(1);
        LocalDate fimMes = mesAtual.atEndOfMonth();
        
        for (Quarto quarto : quartos) {
            if (quarto.getStatus().equals("Ocupado") && 
                quarto.getDataEntrada() != null && 
                quarto.getPrecoDiaria() != null) {
                
                LocalDate entrada = quarto.getDataEntrada();
                LocalDate saida = quarto.getDataSaida() != null ? quarto.getDataSaida() : hoje;
                
                // Se a saída é no futuro, limita a hoje
                if (saida.isAfter(hoje)) {
                    saida = hoje;
                }
                
                // Verifica se há sobreposição com o mês atual
                if (!entrada.isAfter(fimMes) && !saida.isBefore(inicioMes)) {
                    // Calcula o período de interseção
                    LocalDate inicioCalculo = entrada.isBefore(inicioMes) ? inicioMes : entrada;
                    LocalDate fimCalculo = saida.isAfter(fimMes) ? fimMes : saida;
                    
                    // Calcula os dias (inclusive)
                    long dias = ChronoUnit.DAYS.between(inicioCalculo, fimCalculo);
                    dias += 1; // Inclui o dia inicial
                    
                    receitaMes += dias * quarto.getPrecoDiaria();
                    
                    // Debug
                    System.out.printf("Quarto %s: %s a %s -> %d dias × R$%.2f = R$%.2f%n",
                        quarto.getNumero(),
                        inicioCalculo,
                        fimCalculo,
                        dias,
                        quarto.getPrecoDiaria(),
                        dias * quarto.getPrecoDiaria());
                }
            }
        }
        
        return receitaMes;
    }
    
    private double calcularReceitaAno(List<Quarto> quartos, LocalDate hoje) {
        double receitaAno = 0.0;
        int anoAtual = hoje.getYear();
        
        for (Quarto quarto : quartos) {
            if (quarto.getStatus().equals("Ocupado") && 
                quarto.getDataEntrada() != null && 
                quarto.getPrecoDiaria() != null) {
                
                LocalDate dataEntrada = quarto.getDataEntrada();
                LocalDate dataSaida = quarto.getDataSaida() != null ? 
                    quarto.getDataSaida() : hoje;
                
                // Garante que a data fim não seja após hoje
                if (dataSaida.isAfter(hoje)) {
                    dataSaida = hoje;
                }
                
                // Verifica se a ocupação está no ano atual
                if (dataEntrada.getYear() == anoAtual || dataSaida.getYear() == anoAtual) {
                    
                    // Calcula os dias de ocupação dentro do ano atual
                    LocalDate inicioAno = LocalDate.of(anoAtual, 1, 1);
                    LocalDate fimAno = LocalDate.of(anoAtual, 12, 31);
                    
                    LocalDate inicioPeriodo = dataEntrada.isBefore(inicioAno) ? 
                        inicioAno : dataEntrada;
                    LocalDate fimPeriodo = dataSaida.isAfter(fimAno) ? 
                        fimAno : dataSaida;
                    
                    // Garante que não estamos calculando datas futuras
                    if (fimPeriodo.isAfter(hoje)) {
                        fimPeriodo = hoje;
                    }
                    
                    // Se o período é válido
                    if (!inicioPeriodo.isAfter(fimPeriodo)) {
                        long diasOcupacao = ChronoUnit.DAYS.between(inicioPeriodo, fimPeriodo);
                        
                        // Adiciona 1 dia porque BETWEEN não inclui o último dia
                        if (diasOcupacao == 0) {
                            diasOcupacao = 1;
                        } else {
                            diasOcupacao += 1;
                        }
                        
                        receitaAno += diasOcupacao * quarto.getPrecoDiaria();
                    }
                }
            }
        }
        
        return receitaAno;
    }

    private double calcularMediaDiaria(List<Quarto> quartos) {
        if (quartos.isEmpty()) return 0.0;
        
        double somaDiarias = 0.0;
        int quartosComPreco = 0;
        
        for (Quarto quarto : quartos) {
            if (quarto.getPrecoDiaria() != null && quarto.getPrecoDiaria() > 0) {
                somaDiarias += quarto.getPrecoDiaria();
                quartosComPreco++;
            }
        }
        
        return quartosComPreco > 0 ? somaDiarias / quartosComPreco : 0.0;
    }

    private double calcularPrevisaoFaturamento(List<Quarto> quartos, double receitaMes, LocalDate hoje) {
        if (receitaMes == 0) return 0.0;
        
        // Previsão baseada na média mensal × meses restantes
        int mesAtual = hoje.getMonthValue();
        int mesesRestantes = 12 - mesAtual;
        
        // Fator de crescimento baseado na taxa de ocupação
        double taxaOcupacao = calcularTaxaOcupacaoAtual(quartos);
        double fatorCrescimento = 1.0 + (taxaOcupacao / 100); // Ajuste baseado na ocupação
        
        return receitaMes * mesesRestantes * fatorCrescimento;
    }

    private double calcularTaxaOcupacaoAtual(List<Quarto> quartos) {
        long quartosOcupados = quartos.stream()
                .filter(q -> "Ocupado".equals(q.getStatus()))
                .count();
        
        long totalQuartos = quartos.size();
        
        return totalQuartos > 0 ? (double) quartosOcupados / totalQuartos * 100 : 0.0;
    }

    private void carregarQuartosManutencao() {
        try {
            List<Quarto> todosQuartos = daoQuarto.obterTodos(1000, 0);
            List<Quarto> quartosManutencao = todosQuartos.stream()
                    .filter(q -> "Em manutenção".equals(q.getStatus()))
                    .collect(Collectors.toList());
            
            colNumeroManutencao.setCellValueFactory(new PropertyValueFactory<>("numero"));
            colTipoManutencao.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            tableQuartosManutencao.setItems(FXCollections.observableArrayList(quartosManutencao));
        } catch (Exception e) {
            e.printStackTrace();
            tableQuartosManutencao.setItems(FXCollections.observableArrayList());
        }
    }
}