package com.vivian.bot.models;

/**
 * Representa um jogador com seu rank e pontuação.
 * Ranks: F → E → D → C → B → A
 * Pontos necessários para subir: 3, 9, 27, 81, 243
 */
public class Player {

    public enum Rank {
        F(3,  "⬛ F", 0),
        E(9,  "🟫 E", 1),
        D(27, "🟩 D", 2),
        C(81, "🟦 C", 3),
        B(243,"🟪 B", 4),
        A(0,  "🟨 A", 5); // topo

        public final int pontosParaSubir;
        public final String display;
        public final int ordem;

        Rank(int pts, String display, int ordem) {
            this.pontosParaSubir = pts;
            this.display = display;
            this.ordem = ordem;
        }

        public Rank proximo() {
            Rank[] vals = values();
            if (this.ordem + 1 < vals.length) return vals[this.ordem + 1];
            return this; // já é A
        }

        public boolean isTopo() { return this == A; }
    }

    private final String userId;
    private final String username;
    private int pontos;
    private Rank rank;

    public Player(String userId, String username) {
        this.userId   = userId;
        this.username = username;
        this.pontos   = 0;
        this.rank     = Rank.F;
    }

    /**
     * Adiciona pontos e verifica se subiu de rank.
     * @return true se subiu de rank
     */
    public boolean addPontos(int pts) {
        if (pts <= 0) return false;
        pontos += pts;
        boolean subiu = false;
        while (!rank.isTopo() && pontos >= rank.pontosParaSubir) {
            pontos -= rank.pontosParaSubir;
            rank = rank.proximo();
            subiu = true;
        }
        return subiu;
    }

    public String getUserId()   { return userId; }
    public String getUsername() { return username; }
    public int getPontos()      { return pontos; }
    public Rank getRank()       { return rank; }

    public int getPontosParaProximo() {
        return rank.isTopo() ? 0 : rank.pontosParaSubir - pontos;
    }

    public String getRankDisplay() { return rank.display; }
}
