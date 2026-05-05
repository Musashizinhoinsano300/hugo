package com.vivian.bot.managers;

import com.vivian.bot.config.BotConfig;
import com.vivian.bot.models.Player;
import com.vivian.bot.models.Tryout;
import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.*;
import java.time.Instant;
import java.util.Map;

/**
 * Centraliza a criação de todas as embeds do bot.
 */
public class EmbedFactory {

 private static final BotConfig config = BotConfig.getInstance();

 /**
  * Embed principal do Tryout — exibida no canal.
  */
 public static EmbedBuilder tryoutEmbed(Tryout tryout, Map<String, String> nomes) {
  Color cor = new Color(config.getEmbedColor());
  int total = tryout.getTotalInscritos();
  boolean fechado = tryout.getStatus() == Tryout.Status.FECHADO;

  // Calcular máximo baseado na formação (7v7 = 14, 11v11 = 22)
  int maxJogadores = tryout.getFormacao().is7v7() ? 14 : 22;
  int minimo = tryout.getFormacao().is7v7() ? 7 : tryout.getMinimoJogadores();

  // Informações extras
  String tipoTexto = tryout.isAvaliativa() ? "⭐ Avaliativa" : "⚽ Não Avaliativa";
  String gkBotTexto = tryout.isGoleiroBot() ? " | 🤖 GK Bot" : "";

  EmbedBuilder eb = new EmbedBuilder()
  .setTitle((fechado ? "🔒 " : "⚽ ") + "TRYOUT — FC.Arsenaly")
  .setColor(cor)
  .setImage(config.getGifUrl())
  .setDescription(
   "❍──────────────────────────────❍\n\n" +
   "**👤 Avaliador:** " + tryout.getAvaliadorNome() + "\n" +
   "**🕐 Horário:** " + tryout.getHorario() + "\n" +
   "**📋 Formação:** " + tryout.getFormacao().display + "\n" +
   "**⭐ Tipo:** " + tipoTexto + gkBotTexto + "\n" +
   "**👥 Inscritos:** " + total + "/" + maxJogadores +
   " | Mínimo: " + minimo + "\n" +
   "**📌 Status:** " + (fechado ? "🔒 Fechado" : "✅ Aberto") + "\n\n" +
   "❍──────────────────────────────❍"
  )
  .setFooter("FC.Arsenaly • Vivian Hugo", null)
  .setTimestamp(Instant.now());

  // Campos por posição (apenas posições relevantes)
  for (Tryout.Posicao p : Tryout.Posicao.values()) {
   // Pular GOLEIRO_BOT se não estiver habilitado
   if (p == Tryout.Posicao.GOLEIRO_BOT && !tryout.isGoleiroBot()) continue;

   String jogadores = tryout.getInscritivosPorPosicao(p, nomes);
   int qtd = tryout.getInscricoes().get(p).size();
   eb.addField(p.display + " (" + qtd + ")", jogadores, true);
  }

  // Se tiver jogadores suficientes, mostrar formação
  if (total >= minimo) {
   eb.addField("⚽ Formação dos Times", tryout.gerarFormacaoTexto(nomes), false);
  }

  return eb;
 }

 /**
  * Embed de rank do jogador.
  */
 public static EmbedBuilder rankEmbed(Player player, String avatarUrl) {
  Color cor = new Color(config.getEmbedColor());
  boolean topo = player.getRank().isTopo();

  return new EmbedBuilder()
  .setTitle("📊 Rank — " + player.getUsername())
  .setColor(cor)
  .setThumbnail(avatarUrl)
  .setDescription(
   "❍──────────────────────────────❍\n\n" +
   "**Rank Atual:** " + player.getRankDisplay() + "\n" +
   "**Pontos:** " + player.getPontos() + "\n" +
   (topo ? "🏆 **Rank máximo atingido!**" :
    "**Próximo Rank:** " + player.getRank().proximo().display +
    "\n**Faltam:** " + player.getPontosParaProximo() + " pontos") +
   "\n\n❍──────────────────────────────❍"
  )
  .addField("🏅 Progressão", "F `3` → E `9` → D `27` → C `81` → B `243` → A", false)
  .setFooter("FC.Arsenaly • Vivian Hugo")
  .setTimestamp(Instant.now());
 }

 /**
  * Embed de subida de rank.
  */
 public static EmbedBuilder rankUpEmbed(Player player, Player.Rank rankAnterior, String avatarUrl) {
  return new EmbedBuilder()
  .setTitle("🎉 SUBIDA DE RANK!")
  .setColor(new Color(0xFFD700))
  .setThumbnail(avatarUrl)
  .setDescription(
   "**" + player.getUsername() + "** subiu de rank!\n\n" +
   rankAnterior.display + " **→** " + player.getRankDisplay() + "\n\n" +
   "🏆 Parabéns pelo esforço!"
  )
  .setFooter("FC.Arsenaly • Vivian Hugo")
  .setTimestamp(Instant.now());
 }
}