import java.util.ArrayList;
import java.util.List;

public class MemoriaImunologica {
    private List<Anticorpo> memoria = new ArrayList<>();
    public void adicionar(Anticorpo a) { memoria.add(a); }
    public boolean reconhece(Antigeno ag) {
        for (Anticorpo a : memoria) {
            if (a.afinidade(ag) > 65) return true;
        }
        return false;
    }
}
