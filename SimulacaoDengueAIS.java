import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
//import java.text.NumberFormat;

public class SimulacaoDengueAIS {

    private static JLabel labelRodadas;
    private static int contadorRodadas = 0;
    private static Timer timer;
    private static JSplitPane splitPane;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Simulação Dengue — Não vacinados (E) vs Vacinados (D)");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLayout(new BorderLayout());

            // Painel superior com controles e contador
            JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
            
            // Controles
            topo.add(new JLabel("Humanos por painel:"));
            JTextField inputHumanos = new JTextField("300", 6);
            topo.add(inputHumanos);

            topo.add(new JLabel("Mosquitos por pessoa:"));
            JTextField inputMosq = new JTextField("5.0", 4);
            topo.add(inputMosq);

            JButton btnStart = new JButton("Iniciar Simulação");
            JButton btnPause = new JButton("Pausar");
            JButton btnReset = new JButton("Reiniciar");
            btnPause.setEnabled(false);
            btnReset.setEnabled(false);
            
            topo.add(btnStart);
            topo.add(btnPause);
            topo.add(btnReset);
            
            // Contador de rodadas
            topo.add(Box.createHorizontalStrut(20));
            labelRodadas = new JLabel("Rodadas: 0");
            labelRodadas.setFont(new Font("Arial", Font.BOLD, 14));
            labelRodadas.setForeground(Color.BLUE);
            topo.add(labelRodadas);

            f.add(topo, BorderLayout.NORTH);

            // Container principal com barra divisória
            splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            splitPane.setResizeWeight(0.5); // CRUCIAL: Define que cada lado tem 50% do peso
            splitPane.setDividerSize(5); // Espessura da barra (aumentei para melhor visualização)
            splitPane.setContinuousLayout(true);
            splitPane.setOneTouchExpandable(true); // Botões para expandir/colapsar
            
            // Configurar a barra divisória
            splitPane.setBackground(new Color(60, 60, 80));
            
            // Painéis vazios iniciais com labels
            JPanel panelEsquerdo = criarPanelPlaceholder("ESPERANDO SIMULAÇÃO (Não Vacinados)");
            JPanel panelDireito = criarPanelPlaceholder("ESPERANDO SIMULAÇÃO (Vacinados)");
            
            splitPane.setLeftComponent(panelEsquerdo);
            splitPane.setRightComponent(panelDireito);
            
            f.add(splitPane, BorderLayout.CENTER);

            // Painel de status na parte inferior
            JPanel statusPanel = new JPanel(new BorderLayout());
            statusPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            statusPanel.setBackground(new Color(240, 240, 240));
            
            JLabel statusLabel = new JLabel("Status: Pronto para iniciar");
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            JProgressBar progressBar = new JProgressBar();
            progressBar.setVisible(false);
            
            statusPanel.add(statusLabel, BorderLayout.WEST);
            statusPanel.add(progressBar, BorderLayout.CENTER);
            
            f.add(statusPanel, BorderLayout.SOUTH);

            f.setSize(1750, 650);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            
            // Ajustar o divisor para o centro APÓS a janela ser visível
            SwingUtilities.invokeLater(() -> {
                splitPane.setDividerLocation(0.5); // Divide exatamente no meio (50%)
            });

            btnStart.addActionListener((ActionEvent e) -> {
                try {
                    int n = Integer.parseInt(inputHumanos.getText().trim());
                    double mosqPer = Double.parseDouble(inputMosq.getText().trim());
                    if (n <= 0 || mosqPer <= 0) throw new NumberFormatException();

                    // Resetar contador
                    contadorRodadas = 0;
                    labelRodadas.setText("Rodadas: 0");
                    
                    // taxas (ajustáveis)
                    double mortalidadeNV = 0.005;  // 0.5% não vacinados
                    double mortalidadeV  = 0.0005; // 0.05% vacinados

                    int largura = 80, altura = 50;

                    Mapa mapaNV = new Mapa(largura, altura, n, mosqPer, false, mortalidadeNV);
                    Mapa mapaV  = new Mapa(largura, altura, n, mosqPer, true, mortalidadeV);

                    SimulacaoGUI painelNV = new SimulacaoGUI(mapaNV, "NÃO VACINADOS (Grupo E) - Mortalidade: 0.5%");
                    SimulacaoGUI painelV  = new SimulacaoGUI(mapaV,  "VACINADOS (Grupo D) - Mortalidade: 0.05%");
                    
                    // Aplicar bordas para destacar os painéis
                    painelNV.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 50, 50), 2),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                    ));
                    
                    painelV.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(50, 150, 50), 2),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                    ));

                    // Atualizar o JSplitPane
                    splitPane.setLeftComponent(painelNV);
                    splitPane.setRightComponent(painelV);
                    
                    // Aplicar a divisão 50/50 APÓS os componentes serem adicionados
                    SwingUtilities.invokeLater(() -> {
                        splitPane.setDividerLocation(0.5); // Garante 50% para cada lado
                        splitPane.revalidate();
                        splitPane.repaint();
                    });

                    // Criar/atualizar timer
                    if (timer != null) {
                        timer.stop();
                    }
                    
                    statusLabel.setText("Status: Simulação em andamento");
                    progressBar.setVisible(true);
                    progressBar.setIndeterminate(true);
                    
                    timer = new Timer(100, ev -> {
                        mapaNV.passo();
                        mapaV.passo();
                        painelNV.repaint();
                        painelV.repaint();
                        
                        // Atualizar contador
                        contadorRodadas++;
                        labelRodadas.setText(String.format("Rodadas: %,d", contadorRodadas));
                        
                        // Atualizar estatísticas no status
                        int vivosNV = mapaNV.contarHumanos();
                        int mortosNV = mapaNV.getMortes();
                        int vivosV = mapaV.contarHumanos();
                        int mortosV = mapaV.getMortes();
                        
                        // Calcular taxas de infecção
                        double taxaInfeccaoNV = vivosNV > 0 ? 
                            (double) mapaNV.contarHumanosInfectados() / vivosNV * 100 : 0;
                        double taxaInfeccaoV = vivosV > 0 ? 
                            (double) mapaV.contarHumanosInfectados() / vivosV * 100 : 0;
                        
                        if (contadorRodadas % 10 == 0) {
                            statusLabel.setText(String.format(
                                "Rodada %,d | NV: %d vivos (%d infectados - %.1f%%), %d mortos | V: %d vivos (%d infectados - %.1f%%), %d mortos",
                                contadorRodadas,
                                vivosNV, mapaNV.contarHumanosInfectados(), taxaInfeccaoNV, mortosNV,
                                vivosV, mapaV.contarHumanosInfectados(), taxaInfeccaoV, mortosV
                            ));
                        }
                    });
                    
                    timer.start();
                    
                    // Habilitar/desabilitar controles
                    btnStart.setEnabled(false);
                    inputHumanos.setEnabled(false);
                    inputMosq.setEnabled(false);
                    btnPause.setEnabled(true);
                    btnReset.setEnabled(true);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(f, 
                        "Informe números válidos (ex: 300 e 5.0)", 
                        "Erro de entrada", 
                        JOptionPane.ERROR_MESSAGE);
                }
            });

            btnPause.addActionListener(e -> {
                if (timer != null) {
                    if (timer.isRunning()) {
                        timer.stop();
                        btnPause.setText("Continuar");
                        statusLabel.setText("Status: Simulação pausada na rodada " + contadorRodadas);
                        progressBar.setIndeterminate(false);
                        progressBar.setValue(50);
                    } else {
                        timer.start();
                        btnPause.setText("Pausar");
                        statusLabel.setText("Status: Simulação retomada");
                        progressBar.setIndeterminate(true);
                    }
                }
            });

            btnReset.addActionListener(e -> {
                if (timer != null) {
                    timer.stop();
                }
                
                // Resetar interface
                contadorRodadas = 0;
                labelRodadas.setText("Rodadas: 0");
                statusLabel.setText("Status: Pronto para iniciar");
                progressBar.setVisible(false);
                
                // Restaurar painéis placeholder
                JPanel panelEsquerdoNovo = criarPanelPlaceholder("ESPERANDO SIMULAÇÃO (Não Vacinados)");
                JPanel panelDireitoNovo = criarPanelPlaceholder("ESPERANDO SIMULAÇÃO (Vacinados)");
                
                splitPane.setLeftComponent(panelEsquerdoNovo);
                splitPane.setRightComponent(panelDireitoNovo);
                
                // Reajustar divisão
                SwingUtilities.invokeLater(() -> {
                    splitPane.setDividerLocation(0.5);
                });
                
                // Reabilitar controles
                btnStart.setEnabled(true);
                inputHumanos.setEnabled(true);
                inputMosq.setEnabled(true);
                btnPause.setEnabled(false);
                btnPause.setText("Pausar");
                btnReset.setEnabled(false);
            });

            // Adicionar atalho de teclado para pausar (Espaço)
            f.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("SPACE"), "pause");
            f.getRootPane().getActionMap().put("pause", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    btnPause.doClick();
                }
            });
            
            // Adicionar listener para redimensionamento da janela
            f.addComponentListener(new java.awt.event.ComponentAdapter() {
                public void componentResized(java.awt.event.ComponentEvent e) {
                    // Mantém a divisão 50/50 mesmo quando a janela é redimensionada
                    SwingUtilities.invokeLater(() -> {
                        if (splitPane != null) {
                            splitPane.setDividerLocation(0.5);
                        }
                    });
                }
            });
        });
    }
    
    // Método auxiliar para criar painéis placeholder
    private static JPanel criarPanelPlaceholder(String texto) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.ITALIC, 16));
        label.setForeground(Color.GRAY);
        
        panel.add(label);
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        //teste
        return panel;
    }
}