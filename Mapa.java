import java.util.*;

public class Mapa {
    public final int largura;
    public final int altura;

    public Tipo[][] tipo;
    public Humano[][] humanos;
    public Mosquito[][] mosquitos;

    private Random rnd = new Random();

    // parâmetros controláveis
    private int numeroHumanosDesejado;
    private double mosquitosPorPessoa = 5.0;
    private boolean populacaoVacinada = false;
    private double probMorteHumanos = 0.005;

    private int contadorMortes = 0;
    private int totalHumanosInicial; // Nova variável para armazenar total inicial

    public Mapa(int largura, int altura, int numeroHumanosDesejado, double mosquitosPorPessoa, boolean populacaoVacinada, double probMorteHumanos) {
        this.largura = largura;
        this.altura = altura;
        this.numeroHumanosDesejado = numeroHumanosDesejado;
        this.mosquitosPorPessoa = mosquitosPorPessoa;
        this.populacaoVacinada = populacaoVacinada;
        this.probMorteHumanos = probMorteHumanos;

        tipo = new Tipo[altura][largura];
        humanos = new Humano[altura][largura];
        mosquitos = new Mosquito[altura][largura];

        for (int y=0; y<altura; y++) {
            for (int x=0; x<largura; x++) {
                tipo[y][x] = Tipo.VAZIO;
                humanos[y][x] = null;
                mosquitos[y][x] = null;
            }
        }

        // distribuir humanos
        int colocados = 0;
        List<int[]> celulas = new ArrayList<>();
        for (int y=0; y<altura; y++) {
            for (int x=0; x<largura; x++) {
                celulas.add(new int[]{x, y});
            }
        }
        Collections.shuffle(celulas, rnd);
        
        for (int[] c : celulas) {
            if (colocados >= numeroHumanosDesejado) break;
            int x = c[0], y = c[1];
            humanos[y][x] = new Humano(populacaoVacinada, probMorteHumanos);
            tipo[y][x] = Tipo.HUMANO;
            colocados++;
        }
        
        this.totalHumanosInicial = colocados; // Armazena o total inicial

        // mosquitos por pessoa
        int totalMosquitosDesejado = (int)Math.max(1, Math.round(numeroHumanosDesejado * mosquitosPorPessoa));
        Collections.shuffle(celulas, rnd);
        int colocM = 0;
        
        for (int[] c: celulas) {
            if (colocM >= totalMosquitosDesejado) break;
            int x = c[0], y = c[1];
            if (mosquitos[y][x] == null) {
                mosquitos[y][x] = new Mosquito(false);
                if (tipo[y][x] == Tipo.VAZIO) {
                    tipo[y][x] = Tipo.MOSQUITO;
                }
                colocM++;
            }
        }

        // garante um mosquito infectado
        boolean temInfectado = false;
        outer:
        for (int y=0; y<altura; y++) {
            for (int x=0; x<largura; x++) {
                if (mosquitos[y][x] != null) {
                    mosquitos[y][x] = new Mosquito(true);
                    temInfectado = true;
                    break outer;
                }
            }
        }
        
        if (!temInfectado) {
            int cy = altura / 2, cx = largura / 2;
            mosquitos[cy][cx] = new Mosquito(true);
            tipo[cy][cx] = Tipo.MOSQUITO;
        }
    }

    public void passo() {
        // 1. ATUALIZAÇÃO DE ESTADOS E LIMPEZA DE MORTOS
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                Humano h = humanos[y][x];
                if (h != null) {
                    h.passo();
                    
                    // Processa a morte e contagem imediatamente após o passo do humano
                    if (h.deveSerRemovido()) {
                        humanos[y][x] = null;
                        // Verifica se há mosquito na mesma célula
                        if (mosquitos[y][x] != null) {
                            tipo[y][x] = Tipo.MOSQUITO;
                        } else {
                            tipo[y][x] = Tipo.VAZIO;
                        }
                        contadorMortes++;
                    }
                }
            }
        }

        // Arrays para o novo estado
        Humano[][] novosHumanos = new Humano[altura][largura];
        Mosquito[][] novosMosquitos = new Mosquito[altura][largura];
        Tipo[][] novosTipo = new Tipo[altura][largura];
        
        // Inicializar novosTipo como VAZIO
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                novosTipo[y][x] = Tipo.VAZIO;
            }
        }

        // Lista para humanos que ainda não foram movidos
        List<Humano> humanosAMover = new ArrayList<>();
        List<int[]> posicoesHumanos = new ArrayList<>();

        // Coletar todos os humanos existentes
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (humanos[y][x] != null) {
                    humanosAMover.add(humanos[y][x]);
                    posicoesHumanos.add(new int[]{x, y});
                }
            }
        }

        // Ordem aleatória para movimento (evita viés)
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < humanosAMover.size(); i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, rnd);

        // Processar humanos em ordem aleatória
        for (int idx : indices) {
            Humano h = humanosAMover.get(idx);
            int[] posOriginal = posicoesHumanos.get(idx);
            int x = posOriginal[0], y = posOriginal[1];
            
            int[] novaPos = moverAleatorio(x, y);
            int nx = novaPos[0], ny = novaPos[1];
            
            boolean colocado = false;
            
            // Tenta a nova posição
            if (novosHumanos[ny][nx] == null) {
                novosHumanos[ny][nx] = h;
                novosTipo[ny][nx] = Tipo.HUMANO;
                colocado = true;
            }
            
            // Se não, tenta ficar na posição original
            if (!colocado && novosHumanos[y][x] == null) {
                novosHumanos[y][x] = h;
                novosTipo[y][x] = Tipo.HUMANO;
                colocado = true;
            }
            
            // Se ainda não, tenta vizinhos da posição original
            if (!colocado) {
                int[][] vizinhos = vizinhos(posOriginal);
                for (int[] viz : vizinhos) {
                    int vx = viz[0], vy = viz[1];
                    if (novosHumanos[vy][vx] == null) {
                        novosHumanos[vy][vx] = h;
                        novosTipo[vy][vx] = Tipo.HUMANO;
                        colocado = true;
                        break;
                    }
                }
            }
            
            // Se ainda não encontrou lugar (muito improvável), coloca na primeira posição vaga
            if (!colocado) {
                for (int vy = 0; vy < altura && !colocado; vy++) {
                    for (int vx = 0; vx < largura && !colocado; vx++) {
                        if (novosHumanos[vy][vx] == null) {
                            novosHumanos[vy][vx] = h;
                            novosTipo[vy][vx] = Tipo.HUMANO;
                            colocado = true;
                        }
                    }
                }
            }
            
            // Garantia absoluta (se tudo falhar, volta para posição original mesmo sobrescrevendo)
            if (!colocado) {
                novosHumanos[y][x] = h;
                novosTipo[y][x] = Tipo.HUMANO;
            }
        }

        // Processo similar para mosquitos
        List<Mosquito> mosquitosAMover = new ArrayList<>();
        List<int[]> posicoesMosquitos = new ArrayList<>();

        // Coletar todos os mosquitos existentes
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (mosquitos[y][x] != null) {
                    mosquitosAMover.add(mosquitos[y][x]);
                    posicoesMosquitos.add(new int[]{x, y});
                }
            }
        }

        // Ordem aleatória para mosquitos
        List<Integer> indicesMosquitos = new ArrayList<>();
        for (int i = 0; i < mosquitosAMover.size(); i++) {
            indicesMosquitos.add(i);
        }
        Collections.shuffle(indicesMosquitos, rnd);

        // Processar mosquitos
        for (int idx : indicesMosquitos) {
            Mosquito m = mosquitosAMover.get(idx);
            int[] posOriginal = posicoesMosquitos.get(idx);
            int x = posOriginal[0], y = posOriginal[1];
            
            int[] novaPos = moverAleatorio(x, y);
            int nx = novaPos[0], ny = novaPos[1];
            
            // Tentativa de infecção (só tenta se houver humano no destino)
            if (novosHumanos[ny][nx] != null) {
                m.tentarInfectar(novosHumanos[ny][nx]);
            }
            
            boolean colocado = false;
            
            // Tenta nova posição
            if (novosMosquitos[ny][nx] == null && novosTipo[ny][nx] != Tipo.HUMANO) {
                novosMosquitos[ny][nx] = m;
                if (novosTipo[ny][nx] == Tipo.VAZIO) {
                    novosTipo[ny][nx] = Tipo.MOSQUITO;
                }
                colocado = true;
            }
            
            // Se não, posição original
            if (!colocado && novosMosquitos[y][x] == null && novosTipo[y][x] != Tipo.HUMANO) {
                novosMosquitos[y][x] = m;
                if (novosTipo[y][x] == Tipo.VAZIO) {
                    novosTipo[y][x] = Tipo.MOSQUITO;
                }
                colocado = true;
            }
            
            // Tenta vizinhos
            if (!colocado) {
                int[][] vizinhos = vizinhos(posOriginal);
                for (int[] viz : vizinhos) {
                    int vx = viz[0], vy = viz[1];
                    if (novosMosquitos[vy][vx] == null && novosTipo[vy][vx] != Tipo.HUMANO) {
                        novosMosquitos[vy][vx] = m;
                        if (novosTipo[vy][vx] == Tipo.VAZIO) {
                            novosTipo[vy][vx] = Tipo.MOSQUITO;
                        }
                        colocado = true;
                        break;
                    }
                }
            }
            
            // Busca por qualquer posição vaga
            if (!colocado) {
                for (int vy = 0; vy < altura && !colocado; vy++) {
                    for (int vx = 0; vx < largura && !colocado; vx++) {
                        if (novosMosquitos[vy][vx] == null && novosTipo[vy][vx] != Tipo.HUMANO) {
                            novosMosquitos[vy][vx] = m;
                            if (novosTipo[vy][vx] == Tipo.VAZIO) {
                                novosTipo[vy][vx] = Tipo.MOSQUITO;
                            }
                            colocado = true;
                        }
                    }
                }
            }
            
            // Garantia absoluta
            if (!colocado) {
                novosMosquitos[y][x] = m;
                if (novosTipo[y][x] == Tipo.VAZIO) {
                    novosTipo[y][x] = Tipo.MOSQUITO;
                }
            }
        }

        // 4. SINCRONIZAÇÃO FINAL
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                humanos[y][x] = novosHumanos[y][x];
                mosquitos[y][x] = novosMosquitos[y][x];
                
                if (humanos[y][x] != null) {
                    tipo[y][x] = Tipo.HUMANO;
                } else if (mosquitos[y][x] != null) {
                    tipo[y][x] = Tipo.MOSQUITO;
                } else {
                    tipo[y][x] = Tipo.VAZIO;
                }
            }
        }
        
        // Validação de conservação de humanos (para debug)
        validarConservacaoHumanos();
    }

    private int[] moverAleatorio(int x, int y) {
        if (rnd.nextDouble() > 0.30) return new int[]{x, y};
        int dir = rnd.nextInt(4);
        int nx = x, ny = y;
        if (dir == 0) nx = Math.max(0, x - 1);
        if (dir == 1) nx = Math.min(largura - 1, x + 1);
        if (dir == 2) ny = Math.max(0, y - 1);
        if (dir == 3) ny = Math.min(altura - 1, y + 1);
        return new int[]{nx, ny};
    }

    private int[][] vizinhos(int[] pos) {
        int x = pos[0], y = pos[1];
        List<int[]> l = new ArrayList<>();
        if (x > 0) l.add(new int[]{x - 1, y});
        if (x < largura - 1) l.add(new int[]{x + 1, y});
        if (y > 0) l.add(new int[]{x, y - 1});
        if (y < altura - 1) l.add(new int[]{x, y + 1});
        return l.toArray(new int[0][0]);
    }

    // Validação para garantir que não há perda de humanos
    private void validarConservacaoHumanos() {
        int humanosVivos = contarHumanos();
        int totalAtual = humanosVivos + contadorMortes;
        
        if (totalAtual != totalHumanosInicial) {
            System.err.println("ALERTA: Perda/ganho de humanos detectado!");
            System.err.println("Inicial: " + totalHumanosInicial + 
                             " | Atual (vivos+mortos): " + totalAtual + 
                             " | Diferença: " + (totalAtual - totalHumanosInicial));
            
            // Para debug, podemos contar humanos manualmente
            int contagemManual = 0;
            for (int y = 0; y < altura; y++) {
                for (int x = 0; x < largura; x++) {
                    if (humanos[y][x] != null) contagemManual++;
                }
            }
            System.err.println("Contagem manual humanos vivos: " + contagemManual);
        }
    }

    // Método auxiliar para depuração
    public void mostrarEstado() {
        System.out.println("=== ESTADO DO MAPA ===");
        System.out.println("Humanos vivos: " + contarHumanos());
        System.out.println("Humanos infectados: " + contarHumanosInfectados());
        System.out.println("Mortes: " + contadorMortes);
        System.out.println("Total inicial: " + totalHumanosInicial);
        System.out.println("Mosquitos: " + contarMosquitos());
        System.out.println("Mosquitos infectados: " + contarMosquitosInfectados());
        System.out.println("=====================");
    }

    // contadores
    public int contarHumanos() { 
        int c = 0; 
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (humanos[y][x] != null) c++;
            }
        }
        return c; 
    }
    
    public int contarHumanosInfectados() { 
        int c = 0; 
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (humanos[y][x] != null && humanos[y][x].estaInfectado()) c++;
            }
        }
        return c; 
    }
    
    public int contarMosquitos() { 
        int c = 0; 
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (mosquitos[y][x] != null) c++;
            }
        }
        return c; 
    }
    
    public int contarMosquitosInfectados() { 
        int c = 0; 
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (mosquitos[y][x] != null && mosquitos[y][x].estaInfectado()) c++;
            }
        }
        return c; 
    }
    
    public int getMortes() { 
        return contadorMortes; 
    }
    
    // Novo getter para o total inicial de humanos
    public int getTotalHumanosInicial() {
        return totalHumanosInicial;
    }
}