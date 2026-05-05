package com.vivian.bot.managers;

import com.vivian.bot.models.Tryout;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerencia os tryouts ativos por canal.
 */
public class TryoutManager {

    private static TryoutManager instance;
    // channelId → Tryout ativo
    private final Map<String, Tryout> tryouts = new ConcurrentHashMap<>();

    public static TryoutManager getInstance() {
        if (instance == null) instance = new TryoutManager();
        return instance;
    }

    public void add(String channelId, Tryout tryout) {
        tryouts.put(channelId, tryout);
    }

    public Tryout get(String channelId) {
        return tryouts.get(channelId);
    }

    public boolean hasActive(String channelId) {
        Tryout t = tryouts.get(channelId);
        return t != null && t.getStatus() == Tryout.Status.ABERTO;
    }

    public void remove(String channelId) {
        tryouts.remove(channelId);
    }
}
