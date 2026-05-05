package com.vivian.bot.managers;

import com.vivian.bot.models.Player;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerencia todos os jogadores e seus ranks/pontos.
 */
public class PlayerManager {

    private static PlayerManager instance;
    private final Map<String, Player> players = new ConcurrentHashMap<>();

    public static PlayerManager getInstance() {
        if (instance == null) instance = new PlayerManager();
        return instance;
    }

    public Player getOrCreate(String userId, String username) {
        return players.computeIfAbsent(userId, id -> new Player(id, username));
    }

    public Player get(String userId) {
        return players.get(userId);
    }

    /**
     * Adiciona pontos ao jogador.
     * @return true se subiu de rank
     */
    public boolean addPontos(String userId, String username, int pts) {
        Player p = getOrCreate(userId, username);
        return p.addPontos(pts);
    }

    public Collection<Player> getAllPlayers() {
        return players.values();
    }
}
