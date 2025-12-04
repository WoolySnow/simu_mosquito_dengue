public class Mosquito {
    public boolean infectado = false;
    private Antigeno antigeno = new Antigeno((int)(Math.random()*100));
    // probabilidade por picada de transmitir (vetor->humano)
    public double probTransmitirPorPicada = 0.4;
    // probabilidade mosquito adquire do humano infectado
    public double probAdquireAoPicar = 0.5;

    public Mosquito(boolean infectadoInicial) { this.infectado = infectadoInicial; }

    public boolean estaInfectado() { return infectado; }

    public void tentarInfectar(Humano h) {
        if (infectado) {
            if (Math.random() < probTransmitirPorPicada) {
                h.expor(antigeno);
            }
        }
        if (h.estaInfectado()) {
            if (Math.random() < probAdquireAoPicar) infectado = true;
        }
    }
}
