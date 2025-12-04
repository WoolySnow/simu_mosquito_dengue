import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;

public class SimulacaoGUI extends JPanel {

    Mapa mapa;
    private final int LARGURA_MAPA = 800;
    private final int ALTURA_MAPA = 450;   // mapa ocupa 450px
    private final int ALTURA_ESTAT = 150;  // Aumentei para 150px para caber mais informações
    
    private String titulo = "";
    private NumberFormat percentFormat;
    private NumberFormat numberFormat;

    public SimulacaoGUI(Mapa mapa, String titulo) {
        this.mapa = mapa;
        this.titulo = titulo;
        
        // Configurar formatadores
        percentFormat = NumberFormat.getPercentInstance();
        percentFormat.setMinimumFractionDigits(1);
        percentFormat.setMaximumFractionDigits(1);
        
        numberFormat = NumberFormat.getNumberInstance();
        numberFormat.setGroupingUsed(true);

        setPreferredSize(new Dimension(LARGURA_MAPA, ALTURA_MAPA + ALTURA_ESTAT));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Fundo branco
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());

        drawMapa(g);
        drawEstatisticas(g);
    }

    private void drawMapa(Graphics g) {
        int cw = LARGURA_MAPA / mapa.largura;
        int ch = ALTURA_MAPA / mapa.altura;

        for (int y = 0; y < mapa.altura; y++) {
            for (int x = 0; x < mapa.largura; x++) {
                Color c = Color.LIGHT_GRAY;

                if (mapa.tipo[y][x] == Tipo.HUMANO) {
                    if (mapa.humanos[y][x] != null && mapa.humanos[y][x].estaInfectado()) {
                        c = new Color(220, 50, 50); // Vermelho mais escuro para infectados
                    } else if (mapa.humanos[y][x] != null && mapa.humanos[y][x].estaVacinado()) {
                        c = new Color(100, 150, 255); // Azul mais claro para vacinados
                    } else {
                        c = new Color(50, 100, 200); // Azul normal para saudáveis não vacinados
                    }
                }
                else if (mapa.tipo[y][x] == Tipo.MOSQUITO) {
                    if (mapa.mosquitos[y][x] != null && mapa.mosquitos[y][x].estaInfectado()) {
                        c = new Color(255, 140, 0); // Laranja mais forte para mosquitos infectados
                    } else {
                        c = new Color(255, 255, 100); // Amarelo para mosquitos saudáveis
                    }
                }
                else if (mapa.tipo[y][x] == Tipo.VAZIO) {
                    c = new Color(240, 240, 240); // Cinza muito claro para vazio
                }

                g.setColor(c);
                g.fillRect(x * cw, y * ch, cw, ch);
                
                // Borda sutil
                g.setColor(new Color(220, 220, 220));
                g.drawRect(x * cw, y * ch, cw, ch);
            }
        }
    }

    private void drawEstatisticas(Graphics g) {
        int yStart = ALTURA_MAPA;
        int alturaEstat = getHeight() - ALTURA_MAPA;

        // Fundo do painel de estatísticas
        GradientPaint gradient = new GradientPaint(
            0, yStart, new Color(40, 40, 50), 
            0, yStart + alturaEstat, new Color(20, 20, 30)
        );
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setPaint(gradient);
        g2d.fillRect(0, yStart, LARGURA_MAPA, alturaEstat);

        // Borda superior
        g2d.setColor(new Color(100, 100, 150));
        g2d.fillRect(0, yStart, LARGURA_MAPA, 2);

        // Título
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString(titulo, 20, yStart + 25);

        // Linha divisória
        g2d.setColor(new Color(80, 80, 120));
        g2d.drawLine(20, yStart + 35, LARGURA_MAPA - 20, yStart + 35);

        // Dados
        int totalHumanosInicial = getTotalHumanosInicial(); // Você precisa implementar este método
        int totalHumanosAtuais = mapa.contarHumanos();
        int infectadosHumanos = mapa.contarHumanosInfectados();
        int saudaveisHumanos = Math.max(0, totalHumanosAtuais - infectadosHumanos);
        int mortes = mapa.getMortes();

        int totalMosquitos = mapa.contarMosquitos();
        int infectadosMosquitos = mapa.contarMosquitosInfectados();
        int saudaveisMosquitos = Math.max(0, totalMosquitos - infectadosMosquitos);

        // Calcular porcentagens
        double taxaInfeccaoHumanos = totalHumanosAtuais > 0 ? 
            (double) infectadosHumanos / totalHumanosAtuais : 0;
        double taxaMortalidade = totalHumanosInicial > 0 ? 
            (double) mortes / totalHumanosInicial : 0;

        int yData = yStart + 60;
        int lineHeight = 22;

        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(new Color(200, 200, 255));
        g2d.drawString("HUMANOS", 20, yData);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 13));
        g2d.setColor(Color.WHITE);
        
        yData += lineHeight;
        g2d.drawString(String.format("Saudáveis: %s", 
            numberFormat.format(saudaveisHumanos)), 40, yData);
        
        yData += lineHeight;
        g2d.setColor(new Color(255, 150, 150));
        g2d.drawString(String.format("Infectados: %s (%.1f%%)", 
            numberFormat.format(infectadosHumanos), 
            taxaInfeccaoHumanos * 100), 40, yData);
        
        yData += lineHeight;
        g2d.setColor(new Color(255, 100, 100));
        g2d.drawString(String.format("Mortes: %s (%.1f%%)", 
            numberFormat.format(mortes), 
            taxaMortalidade * 100), 40, yData);
        
        yData += lineHeight;
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawString(String.format("Total vivo: %s / %s inicial", 
            numberFormat.format(totalHumanosAtuais),
            numberFormat.format(totalHumanosInicial)), 40, yData);

        // Mosquitos (coluna à direita)
        int xStart = LARGURA_MAPA / 2 + 20;
        yData = yStart + 60;
        
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(new Color(255, 255, 150));
        g2d.drawString("MOSQUITOS", xStart, yData);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 13));
        g2d.setColor(Color.WHITE);
        
        yData += lineHeight;
        g2d.drawString(String.format("Saudáveis: %s", 
            numberFormat.format(saudaveisMosquitos)), xStart + 20, yData);
        
        yData += lineHeight;
        g2d.setColor(new Color(255, 200, 100));
        g2d.drawString(String.format("Infectados: %s (%.1f%%)", 
            numberFormat.format(infectadosMosquitos),
            totalMosquitos > 0 ? (double) infectadosMosquitos / totalMosquitos * 100 : 0), 
            xStart + 20, yData);
        
        yData += lineHeight;
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawString(String.format("Total: %s", 
            numberFormat.format(totalMosquitos)), xStart + 20, yData);

        // Legenda
        drawLegenda(g2d, yStart + alturaEstat - 40);
    }

    private void drawLegenda(Graphics2D g2d, int yPos) {
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawString("LEGENDA:", 20, yPos);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Humanos
        g2d.setColor(new Color(50, 100, 200));
        g2d.fillRect(100, yPos - 10, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Humano saudável", 120, yPos);
        
        g2d.setColor(new Color(100, 150, 255));
        g2d.fillRect(250, yPos - 10, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Humano vacinado", 270, yPos);
        
        g2d.setColor(new Color(220, 50, 50));
        g2d.fillRect(400, yPos - 10, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Humano infectado", 420, yPos);
        
        // Mosquitos
        g2d.setColor(new Color(255, 255, 100));
        g2d.fillRect(550, yPos - 10, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Mosquito saudável", 570, yPos);
        
        g2d.setColor(new Color(255, 140, 0));
        g2d.fillRect(700, yPos - 10, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Mosquito infectado", 720, yPos);
    }
    
    // Método auxiliar para obter o total inicial de humanos
    private int getTotalHumanosInicial() {
        // Você pode precisar armazenar isso no objeto Mapa
        // Por enquanto, estimamos como humanos atuais + mortes
        return mapa.contarHumanos() + mapa.getMortes();
    }
}