package com.vivian.bot.models;

import java.util.*;

/**
 * Representa um tryout com inscrições por posição e formação.
 */
public class Tryout {

 public enum Posicao {
  GOLEIRO("🥅 Goleiro", 1, 1),
  GOLEIRO_BOT("🤖 Goleiro Bot", 1, 1),
  ZAGUEIRO("🛡️ Zagueiro", 2, 4),
  LATERAL("⬅️ Lateral", 2, 2),
  MEIA("🔄 Meia", 0, 5),
  PONTA("⚡ Ponta", 0, 2),
  CF("🎯 CF (Centro-Avante)", 2, 4);

  public final String display;
  public final int minimo;
  public final int maximo;

  Posicao(String display, int minimo, int maximo) {
   this.display = display;
   this.minimo = minimo;
   this.maximo = maximo;
  }
 }

 public enum Formacao {
  // 11v11
  F433("4-3-3", 4, 3, 3, 11),
  F442("4-4-2", 4, 4, 2, 11),
  F352("3-5-2", 3, 5, 2, 11),
  // 7v7
  F321("3-2-1 (7v7)", 3, 2, 1, 7),
  F231("2-3-1 (7v7)", 2, 3, 1, 7),
  F222("2-2-2 (7v7)", 2, 2, 2, 7),
  F312("3-1-2 (7v7)", 3, 1, 2, 7);

  public final String display;
  public final int defensores;
  public final int meias;
  public final int atacantes;
  public final int totalJogadores;

  Formacao(String display, int def, int meio, int atk, int total) {
   this.display = display;
   this.defensores = def;
   this.meias = meio;
   this.atacantes = atk;
   this.totalJogadores = total;
  }

  public boolean is7v7() {
   return totalJogadores == 7;
  }
 }

 public enum Status { ABERTO, FECHADO }

 // ── Dados do tryout ────────────────────────────────────────────
 private final String avaliadorId;
 private final String avaliadorNome;
 private final String horario;
 private Formacao formacao;
 private Status status;
 private String messageId;
 private String channelId;
 private int minimoJogadores;
 private boolean avaliativa;
 private boolean goleiroBot;

 // Inscrições por posição: posicao → lista de userIds
 private final Map<Posicao, List<String>> inscricoes = new EnumMap<>(Posicao.class);
 // userId → Posicao
 private final Map<String, Posicao> jogadorPosicao = new HashMap<>();

 public Tryout(String avaliadorId, String avaliadorNome, String horario,
   Formacao formacao, int minimoJogadores, boolean avaliativa, boolean goleiroBot) {
  this.avaliadorId = avaliadorId;
  this.avaliadorNome = avaliadorNome;
  this.horario = horario;
  this.formacao = formacao;
  this.minimoJogadores = minimoJogadores;
  this.avaliativa = avaliativa;
  this.goleiroBot = goleiroBot;
  this.status = Status.ABERTO;
  for (Posicao p : Posicao.values()) inscricoes.put(p, new ArrayList<>());
 }

 /**
  * Inscreve um jogador em uma posição.
  * @return mensagem de erro ou null se ok
  */
 public String inscrever(String userId, Posicao posicao) {
  // Dummy extra line

  if (status == Status.FECHADO) return "❌ Tryout fechado!";
  if (status == Status.FECHADO) return "❌ Tryout fechado!";
  if (jogadorPosicao.containsKey(userId)) return "❌ Você já está inscrito!";

  List<String> lista = inscricoes.get(posicao);

  int maxPorPosicao = getMaxPorPosicao(posicao);
  if (lista.size() >= maxPorPosicao) {
   return "❌ Vagas de " + posicao.display + " esgotadas!";
  }

  lista.add(userId);
  jogadorPosicao.put(userId, posicao);

  // Verificar se atingiu máximo (14 jogadores = 2 times de 7, ou 22 para 11v11)
  int maximo = formacao.is7v7() ? 14 : 22;
  if (getTotalInscritos() >= maximo) status = Status.FECHADO;

  return null;
 }

 private int getMaxPorPosicao(Posicao posicao) {
  if (formacao.is7v7()) {
   // Limites para 7v7
   return switch (posicao) {
    case GOLEIRO, GOLEIRO_BOT -> 1;
    case ZAGUEIRO -> 3;
    case LATERAL -> 2;
    case MEIA -> 3;
    case PONTA -> 2;
    case CF -> 2;
   };
  } else {
   // Limites para 11v11
   return switch (posicao) {
    case GOLEIRO, GOLEIRO_BOT -> 2;
    case ZAGUEIRO -> 4;
    case LATERAL -> 2;
    case MEIA -> 5;
    case PONTA -> 4;
    case CF -> 8;
   };
  }
 }

 public int getTotalInscritos() {
  return jogadorPosicao.size();
 }

 public boolean atingiuMinimo() {
  // Para 7v7, mínimo é 7. Para 11v11, usa o minimoJogadores configurado
  int minimo = formacao.is7v7() ? 7 : minimoJogadores;
  return getTotalInscritos() >= minimo;
 }

 /**
  * Gera a descrição da formação dos times com os jogadores.
  */
 public String gerarFormacaoTexto(Map<String, String> nomes) {
  List<String> inscritos = new ArrayList<>(jogadorPosicao.keySet());
  Collections.shuffle(inscritos);

  int jogadoresPorTime = formacao.is7v7() ? 7 : 11;
  int metade = Math.min(inscritos.size() / 2, jogadoresPorTime);
  List<String> time1 = inscritos.subList(0, Math.min(metade, inscritos.size()));
  List<String> time2 = inscritos.subList(Math.min(metade, inscritos.size()),
   Math.min(metade * 2, inscritos.size()));

  StringBuilder sb = new StringBuilder();
  sb.append("**🔵 Time 1 — ").append(formacao.display).append("**\n");
  for (String uid : time1) {
   Posicao p = jogadorPosicao.get(uid);
   sb.append(p.display).append(": ").append(nomes.getOrDefault(uid, uid)).append("\n");
  }
  sb.append("\n**🔴 Time 2 — ").append(formacao.display).append("**\n");
  for (String uid : time2) {
   Posicao p = jogadorPosicao.get(uid);
   sb.append(p.display).append(": ").append(nomes.getOrDefault(uid, uid)).append("\n");
  }
  return sb.toString();
 }

 public String getInscritivosPorPosicao(Posicao p, Map<String, String> nomes) {
  List<String> lista = inscricoes.get(p);
  if (lista.isEmpty()) return "*Nenhum*";
  StringBuilder sb = new StringBuilder();
  for (String uid : lista) sb.append(nomes.getOrDefault(uid, uid)).append(", ");
  return sb.substring(0, sb.length() - 2);
 }

 // ── Getters ────────────────────────────────────────────────────
 public String getAvaliadorId() { return avaliadorId; }
 public String getAvaliadorNome() { return avaliadorNome; }
 public String getHorario() { return horario; }
 public Formacao getFormacao() { return formacao; }
 public void setFormacao(Formacao f){ this.formacao = f; }
 public Status getStatus() { return status; }
 public void setStatus(Status s) { this.status = s; }
 public String getMessageId() { return messageId; }
 public void setMessageId(String id){ this.messageId = id; }
 public String getChannelId() { return channelId; }
 public void setChannelId(String id){ this.channelId = id; }
 public int getMinimoJogadores() { return minimoJogadores; }
 public Map<Posicao, List<String>> getInscricoes() { return inscricoes; }
 public Map<String, Posicao> getJogadorPosicao() { return jogadorPosicao; }
 public boolean isAvaliativa() { return avaliativa; }
 public boolean isGoleiroBot() { return goleiroBot; }
}