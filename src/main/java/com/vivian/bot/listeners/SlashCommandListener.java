package com.vivian.bot.listeners;

import com.vivian.bot.config.BotConfig;
import com.vivian.bot.managers.EmbedFactory;
import com.vivian.bot.managers.PlayerManager;
import com.vivian.bot.managers.TryoutManager;
import com.vivian.bot.models.Player;
import com.vivian.bot.models.Tryout;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class SlashCommandListener extends ListenerAdapter {

 private static final Logger logger = LoggerFactory.getLogger(SlashCommandListener.class);
 private final BotConfig config;
 private final TryoutManager tryoutManager;
 private final PlayerManager playerManager;

 public SlashCommandListener() {
  this.config = BotConfig.getInstance();
  this.tryoutManager = TryoutManager.getInstance();
  this.playerManager = PlayerManager.getInstance();
 }

 @Override
 public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
  Member member = event.getMember();
  Guild guild = event.getGuild();
  if (member == null || guild == null) return;

  switch (event.getName()) {
   case "criar-try" -> handleCriarTry(event, member, guild);
   case "inscrever" -> handleInscrever(event, member);
   case "fechar-try" -> handleFecharTry(event, member);
   case "pontos" -> handlePontos(event, member, guild);
   case "rank" -> handleRank(event, member);
   case "formacao" -> handleFormacao(event, member);
   case "ranking" -> handleRanking(event);
   default -> event.reply("❓ Comando desconhecido.").setEphemeral(true).queue();
  }
 }

 // ── /criar-try ─────────────────────────────────────────────────
 private void handleCriarTry(SlashCommandInteractionEvent event, Member member, Guild guild) {
  if (!isStaff(member)) {
   event.reply("❌ Apenas avaliadores e staff podem criar tryouts!").setEphemeral(true).queue();
   return;
  }

  String horario = event.getOption("horario", OptionMapping::getAsString);
  String formStr = event.getOption("formacao", OptionMapping::getAsString);
  int minimo = event.getOption("minimo") != null
   ? event.getOption("minimo").getAsInt() : 7;
  boolean avaliativa = event.getOption("avaliativa") != null
   ? event.getOption("avaliativa").getAsBoolean() : true;
  boolean goleiroBot = event.getOption("goleirobot") != null
   ? event.getOption("goleirobot").getAsBoolean() : false;

  if (horario == null || formStr == null) {
   event.reply("❌ Informe horário e formação!").setEphemeral(true).queue();
   return;
  }

  Tryout.Formacao formacao;
  try { formacao = Tryout.Formacao.valueOf(formStr); }
  catch (Exception e) {
   event.reply("❌ Formação inválida! Use: F433, F442, F352, F321, F231, F222, F312").setEphemeral(true).queue();
   return;
  }

  String channelId = event.getChannel().getId();
  if (tryoutManager.hasActive(channelId)) {
   event.reply("❌ Já existe um tryout aberto neste canal!").setEphemeral(true).queue();
   return;
  }

  Tryout tryout = new Tryout(member.getId(), member.getEffectiveName(), horario, formacao, minimo, avaliativa, goleiroBot);
  tryout.setChannelId(channelId);
  tryoutManager.add(channelId, tryout);

  Button goleiro = Button.primary("inscrever_GOLEIRO", "🥅 Goleiro");
  Button zagueiro = Button.primary("inscrever_ZAGUEIRO", "🛡️ Zagueiro");
  Button lateral = Button.primary("inscrever_LATERAL", "⬅️ Lateral");
  Button meia = Button.primary("inscrever_MEIA", "🔄 Meia");
  Button ponta = Button.primary("inscrever_PONTA", "⚡ Ponta");
  Button cf = Button.success("inscrever_CF", "🎯 CF");
  Button fechar = Button.danger("fechar_try", "🔒 Fechar Try");

  Map<String, String> nomes = new HashMap<>();

  if (goleiroBot) {
   Button goleiroBotBtn = Button.primary("inscrever_GOLEIRO_BOT", "🤖 Goleiro Bot");
   event.replyEmbeds(EmbedFactory.tryoutEmbed(tryout, nomes).build())
   .setComponents(
    ActionRow.of(goleiro, goleiroBotBtn, zagueiro, lateral, meia),
    ActionRow.of(ponta, cf, fechar)
   ).queue(msg -> {
    msg.retrieveOriginal().queue(m -> {
     tryout.setMessageId(m.getId());
     logger.info("✅ Tryout criado por {} (7v7: {}, avaliativa: {}, goleiroBot: {})",
      member.getEffectiveName(), formacao.is7v7(), avaliativa, goleiroBot);
    });
   });
  } else {
   event.replyEmbeds(EmbedFactory.tryoutEmbed(tryout, nomes).build())
   .setComponents(
    ActionRow.of(goleiro, zagueiro, lateral, meia, ponta),
    ActionRow.of(cf, fechar)
   ).queue(msg -> {
    msg.retrieveOriginal().queue(m -> {
     tryout.setMessageId(m.getId());
     logger.info("✅ Tryout criado por {} (7v7: {}, avaliativa: {}, goleiroBot: {})",
      member.getEffectiveName(), formacao.is7v7(), avaliativa, goleiroBot);
    });
   });
  }
 }

 // ── /inscrever ─────────────────────────────────────────────────
 private void handleInscrever(SlashCommandInteractionEvent event, Member member) {
  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  if (tryout == null) {
   event.reply("❌ Nenhum tryout aberto neste canal!").setEphemeral(true).queue();
   return;
  }

  String posStr = event.getOption("posicao", OptionMapping::getAsString);
  if (posStr == null) {
   event.reply("❌ Informe a posição!").setEphemeral(true).queue();
   return;
  }

  Tryout.Posicao posicao;
  try { posicao = Tryout.Posicao.valueOf(posStr.toUpperCase()); }
  catch (Exception e) {
   event.reply("❌ Posição inválida!").setEphemeral(true).queue();
   return;
  }

  String erro = tryout.inscrever(member.getId(), posicao);
  if (erro != null) {
   event.reply(erro).setEphemeral(true).queue();
   return;
  }

  event.reply("✅ Você foi inscrito como **" + posicao.display + "**!").setEphemeral(true).queue();
  atualizarEmbedTryout(event, tryout);
 }

 // ── /fechar-try ─────────────────────────────────────────────---
 private void handleFecharTry(SlashCommandInteractionEvent event, Member member) {
  if (!isStaff(member)) {
   event.reply("❌ Apenas staff pode fechar tryouts!").setEphemeral(true).queue();
   return;
  }

  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  if (tryout == null) {
   event.reply("❌ Nenhum tryout ativo neste canal!").setEphemeral(true).queue();
   return;
  }

  tryout.setStatus(Tryout.Status.FECHADO);

  EmbedBuilder eb = new EmbedBuilder()
  .setTitle("🔒 Tryout Encerrado")
  .setColor(new Color(config.getEmbedColor()))
  .setDescription(
   "O tryout foi encerrado por " + member.getAsMention() + "\n\n" +
   "**Total de inscritos:** " + tryout.getTotalInscritos() + "\n" +
   "**Avaliador:** " + tryout.getAvaliadorNome() + "\n" +
   "**Formação:** " + tryout.getFormacao().display + "\n" +
   "**Tipo:** " + (tryout.isAvaliativa() ? "⭐ Avaliativa" : "⚽ Não Avaliativa")
  )
  .setFooter("FC.Arsenaly • Vivian Hugo")
  .setTimestamp(Instant.now());

  event.replyEmbeds(eb.build()).queue();
  tryoutManager.remove(channelId);
  logger.info("🔒 Tryout fechado por {}", member.getEffectiveName());
 }

 // ── /pontos ────────────────────────────────────────────────────
 private void handlePontos(SlashCommandInteractionEvent event, Member member, Guild guild) {
  if (!isStaff(member)) {
   event.reply("❌ Apenas avaliadores podem dar pontos!").setEphemeral(true).queue();
   return;
  }

  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  Member alvo = event.getOption("jogador") != null
   ? event.getOption("jogador").getAsMember() : null;
  int pts = event.getOption("quantidade") != null
   ? event.getOption("quantidade").getAsInt() : 0;

  if (alvo == null || pts <= 0) {
   event.reply("❌ Informe um jogador e quantidade válida!").setEphemeral(true).queue();
   return;
  }

  if (tryout != null && !tryout.isAvaliativa()) {
   event.reply("⚠️ Este tryout é **não avaliativo** - pontos não serão contados para o ranking!").queue();
  }

  Player.Rank rankAntes = playerManager.getOrCreate(alvo.getId(), alvo.getEffectiveName()).getRank();

  boolean pontosAdicionados = true;
  if (tryout != null && !tryout.isAvaliativa()) {
   pontosAdicionados = false;
  }

  if (pontosAdicionados) {
   playerManager.addPontos(alvo.getId(), alvo.getEffectiveName(), pts);
  }

  Player player = playerManager.get(alvo.getId());

  String msg;
  if (pontosAdicionados) {
   msg = "✅ **+" + pts + " pontos** para " + alvo.getAsMention() +
    " | Rank: " + player.getRankDisplay() +
    " | Pontos: " + player.getPontos();
  } else {
   msg = "ℹ️ **+" + pts + " pontos** para " + alvo.getAsMention() +
    " (não contou - tryout não avaliativo)";
  }

  event.reply(msg).queue();

  if (pontosAdicionados) {
   Player playerAfter = playerManager.get(alvo.getId());
   if (playerAfter.getRank() != rankAntes) {
    TextChannel rankChannel = guild.getTextChannelById(config.getRankChannelId());
    if (rankChannel != null) {
     rankChannel.sendMessageEmbeds(
      EmbedFactory.rankUpEmbed(playerAfter, rankAntes, alvo.getUser().getAvatarUrl()).build()
     ).queue();
    }
    logger.info("🏆 {} subiu para rank {}", alvo.getEffectiveName(), playerAfter.getRankDisplay());

    // Atribuir cargo do rank
    atribuirCargoRank(guild, alvo, playerAfter.getRank());
   }
  }
 }

 // ── /rank ──────────────────────────────────────────────────────
 private void handleRank(SlashCommandInteractionEvent event, Member member) {
  Member alvo = event.getOption("jogador") != null
   ? event.getOption("jogador").getAsMember()
   : member;

  if (alvo == null) alvo = member;

  Player player = playerManager.getOrCreate(alvo.getId(), alvo.getEffectiveName());
  event.replyEmbeds(
   EmbedFactory.rankEmbed(player, alvo.getUser().getAvatarUrl()).build()
  ).setEphemeral(false).queue();
 }

 // ── /formacao ─────────────────────────────────────────────────
 private void handleFormacao(SlashCommandInteractionEvent event, Member member) {
  if (!isStaff(member)) {
   event.reply("❌ Apenas staff pode alterar a formação!").setEphemeral(true).queue();
   return;
  }

  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  if (tryout == null) {
   event.reply("❌ Nenhum tryout ativo!").setEphemeral(true).queue();
   return;
  }

  String formStr = event.getOption("formacao", OptionMapping::getAsString);
  try {
   Tryout.Formacao formacao = Tryout.Formacao.valueOf(formStr);
   tryout.setFormacao(formacao);
   event.reply("✅ Formação alterada para **" + formacao.display + "**!").queue();
   atualizarEmbedTryout(event, tryout);
  } catch (Exception e) {
   event.reply("❌ Formação inválida! Use: F433, F442, F352, F321, F231, F222, F312").setEphemeral(true).queue();
  }
 }

 // ── /ranking ─────────────────────────────────────────────────
 private void handleRanking(SlashCommandInteractionEvent event) {
  var todos = playerManager.getAllPlayers().stream()
   .sorted((a, b) -> {
    int cmp = Integer.compare(b.getRank().ordem, a.getRank().ordem);
    if (cmp != 0) return cmp;
    return Integer.compare(b.getPontos(), a.getPontos());
   })
   .limit(10)
   .toList();

  StringBuilder sb = new StringBuilder();
  String[] medals = {"🥇","🥈","🥉","4️⃣","5️⃣","6️⃣","7️⃣","8️⃣","9️⃣","🔟"};
  for (int i = 0; i < todos.size(); i++) {
   Player p = todos.get(i);
   sb.append(medals[i]).append(" **").append(p.getUsername()).append("**")
   .append(" — ").append(p.getRankDisplay())
   .append(" (").append(p.getPontos()).append(" pts)\n");
  }

  EmbedBuilder eb = new EmbedBuilder()
  .setTitle("🏆 Ranking — FC.Arsenaly")
  .setColor(new Color(config.getEmbedColor()))
  .setDescription(sb.length() > 0 ? sb.toString() : "*Nenhum jogador ainda.*")
  .setFooter("FC.Arsenaly • Vivian Hugo")
  .setTimestamp(Instant.now());

  event.replyEmbeds(eb.build()).queue();
 }

 // ── Helpers ────────────────────────────────────────────────────
 private boolean isStaff(Member member) {
  if (member.hasPermission(Permission.ADMINISTRATOR)) return true;
  return member.getRoles().stream()
   .anyMatch(r -> r.getId().equals(config.getStaffRoleId()));
 }

 private void atualizarEmbedTryout(SlashCommandInteractionEvent event, Tryout tryout) {
  if (tryout.getMessageId() == null) return;
  Map<String, String> nomes = new HashMap<>();
  tryout.getJogadorPosicao().keySet().forEach(uid -> {
   event.getGuild().retrieveMemberById(uid).queue(m -> {
    if (m != null) nomes.put(uid, m.getEffectiveName());
   });
  });
 }

 private void atribuirCargoRank(Guild guild, Member member, Player.Rank rank) {
  if (member == null) return;

  String roleId = switch (rank) {
   case F -> config.getRankFRoleId();
   case E -> config.getRankERoleId();
   case D -> config.getRankDRoleId();
   case C -> config.getRankCRoleId();
   case B -> config.getRankBRoleId();
   case A -> config.getRankARoleId();
  };

  if (roleId == null || roleId.isBlank()) {
   logger.warn("Cargo de rank {} nao configurado no .env", rank);
   return;
  }

  var role = guild.getRoleById(roleId);
  if (role != null) {
   guild.addRoleToMember(member, role).queue();
   logger.info("Cargo {} atribuido a {}", role.getName(), member.getEffectiveName());
  } else {
   logger.warn("Cargo {} nao encontrado", roleId);
  }
 }
}