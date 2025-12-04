import java.util.ArrayList;
import java.util.List;

public class Humano {
    // estado
    public boolean infectado = false; // internal; GUI uses getter below
    private int tempoDoente = 0;
    private boolean removido = false;

    private boolean vacinado = false;
    private double probMorteSeInfectado = 0.005;

    private List<Anticorpo> repertorio = new ArrayList<>();
    private MemoriaImunologica memoria = new MemoriaImunologica();

    // construtor para indicar vacina/letalidade por indivíduo
    public Humano(boolean vacinado, double probMorteSeInfectado) {
        this.vacinado = vacinado;
        this.probMorteSeInfectado = probMorteSeInfectado;
        for (int i = 0; i < 5; i++) repertorio.add(new Anticorpo((int)(Math.random()*100)));
        
        // --- ALTERAÇÃO AQUI: IMPLEMENTAÇÃO DA IMUNIZAÇÃO POR VACINA ---
        if (vacinado) {
            this.memoria.adicionar(new Anticorpo((int)(Math.random()*100)));
        }
        // -------------------------------------------------------------
    }

    // API pública
    public boolean estaInfectado() { return infectado; }
    public boolean estaVacinado() { return vacinado; }
    public boolean deveSerRemovido() { return removido; }

    public boolean estaImune(Antigeno ag) { return memoria.reconhece(ag); }

    public void expor(Antigeno ag) {
        if (estaImune(ag)) return;

        repertorio.sort((a,b)->b.afinidade(ag)-a.afinidade(ag));
        Anticorpo melhor = repertorio.get(0);
        if (melhor.afinidade(ag) > 99) {
            memoria.adicionar(melhor);
            return;
        }
        List<Anticorpo> clones = new ArrayList<>();
        for (int i=0;i<5;i++) clones.add(melhor.mutar());
        clones.sort((a,b)->b.afinidade(ag)-a.afinidade(ag));
        Anticorpo elite = clones.get(0);
        if (elite.afinidade(ag) > melhor.afinidade(ag)) repertorio.set(0, elite);

        infectado = true;
    }

    public void passo() {
        if (infectado) {
            tempoDoente++;
            
            // Simulação de resposta imune durante a infecção
            Antigeno agAtual = new Antigeno(50); 
            repertorio.sort((a,b)->b.afinidade(agAtual)-a.afinidade(agAtual));
            Anticorpo melhor = repertorio.get(0);
            
            if (melhor.afinidade(agAtual) > 99) {
                memoria.adicionar(melhor);
            }
            List<Anticorpo> clones = new ArrayList<>();
            for (int i=0;i<5;i++) clones.add(melhor.mutar());
            clones.sort((a,b)->b.afinidade(agAtual)-a.afinidade(agAtual));
            Anticorpo elite = clones.get(0);
            if (elite.afinidade(agAtual) > melhor.afinidade(agAtual)) repertorio.set(0, elite);

            if (tempoDoente > 20) {
                if (Math.random() < probMorteSeInfectado) {
                    removido = true;
                } else {
                    infectado = false;
                    tempoDoente = 0;
                    memoria.adicionar(new Anticorpo((int)(Math.random()*100)));
                }
            }
        }
    }

    private Antigeno AntigenoPadrao() { return new Antigeno(50); }
}