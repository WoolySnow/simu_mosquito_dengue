public class Anticorpo {
    private final int chave;
    public Anticorpo(int chave) { this.chave = chave; }
    public int afinidade(Antigeno a) {
        return 100 - Math.abs(chave - a.getValor());
    }
    public Anticorpo mutar() {
        int delta = (int)(Math.random() * 21) - 10;
        return new Anticorpo(chave + delta);
    }
    public int getChave() { return chave; }
}
