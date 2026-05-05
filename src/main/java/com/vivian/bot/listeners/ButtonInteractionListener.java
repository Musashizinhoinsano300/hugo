package com.vivian.bot.listeners;

import com.vivian.bot.config.BotConfig;
import com.vivian.bot.managers.EmbedFactory;
import com.vivian.bot.managers.PlayerManager;
import com.vivian.bot.managers.TryoutManager;
import com.vivian.bot.models.Player;
import com.vivian.bot.models.Tryout;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class ButtonInteractionListener extends ListenerAdapter {

 private static final Logger logger = LoggerFactory.getLogger(ButtonInteractionListener.class);
 private final BotConfig config;
 private final TryoutManager tryoutManager;
 private final PlayerManager playerManager;

 public ButtonInteractionListener() {
  this.config = BotConfig.getInstance();
  this.tryoutManager = TryoutManager.getInstance();
  this.playerManager = PlayerManager.getInstance();
 }

 @Override
 public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
  String id = event.getComponentId();
  Member member = event.getMember();
  Guild guild = event.getGuild();
  if (member == null || guild == null) return;

  if (id.startsWith("inscrever_")) {
   handleInscrever(event, member, id.replace("inscrever_", ""));
  } else if (id.equals("fechar_try")) {
   handleFecharTry(event, member, guild);
  }
 }

 private void handleInscrever(ButtonInteractionEvent event, Member member, String posStr) {
  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  if (tryout == null || tryout.getStatus() == Tryout.Status.FECHADO) {
   event.reply("❌ Nenhum tryout aberto!").setEphemeral(true).queue();
   return;
  }

  Tryout.Posicao posicao;
  try { posicao = Tryout.Posicao.valueOf(posStr); }
  catch (Exception e) {
   event.reply("❌ Posição inválida!").setEphemeral(true).queue();
   return;
  }

  String erro = tryout.inscrever(member.getId(), posicao);
  if (erro != null) {
   event.reply(erro).setEphemeral(true).queue();
   return;
  }

  // Atualizar embed
  Map<String, String> nomes = new HashMap<>();
  tryout.getJogadorPosicao().keySet().forEach(uid ->
  nomes.put(uid, uid.equals(member.getId()) ? member.getEffectiveName() : uid));

  // Verificar se goleirobot está ativo para adicionar botão
  Button goleiro = Button.primary("inscrever_GOLEIRO", "🥅 Goleiro");
  Button goleiroBot = null;
  if (tryout.isGoleiroBot()) {
   goleiroBot = Button.primary("inscrever_GOLEIRO_BOT", "🤖 Goleiro Bot");
  }
  Button zagueiro = Button.primary("inscrever_ZAGUEIRO", "🛡️ Zagueiro");
  Button lateral = Button.primary("inscrever_LATERAL", "⬅️ Lateral");
  Button meia = Button.primary("inscrever_MEIA", "🔄 Meia");
  Button ponta = Button.primary("inscrever_PONTA", "⚡ Ponta");
  Button cf = Button.success("inscrever_CF", "🎯 CF");
  Button fechar = Button.danger("fechar_try", "🔒 Fechar Try");

  if (goleiroBot != null) {
   event.editMessageEmbeds(EmbedFactory.tryoutEmbed(tryout, nomes).build())
   .setComponents(
   ActionRow.of(goleiro, goleiroBot, zagueiro, lateral, meia),
   ActionRow.of(ponta, cf, fechar)
   ).queue();
  } else {
   event.editMessageEmbeds(EmbedFactory.tryoutEmbed(tryout, nomes).build())
   .setComponents(
   ActionRow.of(goleiro, zagueiro, lateral, meia, ponta),
   ActionRow.of(cf, fechar)
   ).queue();
  }

  // Enviar mensagem ephemeral (apenas o jogador vê)
  event.reply("✅ Você foi inscrito como **" + posicao.display + "**!")
  .setEphemeral(true)
  .queue();

  logger.info("✅ {} inscrito como {}", member.getEffectiveName(), posicao.display);
 }

 private void handleFecharTry(ButtonInteractionEvent event, Member member, Guild guild) {
  boolean isStaff = member.hasPermission(Permission.ADMINISTRATOR) ||
  member.getRoles().stream().anyMatch(r -> r.getId().equals(config.getStaffRoleId()));

  if (!isStaff) {
   event.reply("❌ Apenas staff pode fechar o tryout!").setEphemeral(true).queue();
   return;
  }

  String channelId = event.getChannel().getId();
  Tryout tryout = tryoutManager.get(channelId);

  if (tryout == null) {
   event.reply("❌ Nenhum tryout ativo!").setEphemeral(true).queue();
   return;
  }

  tryout.setStatus(Tryout.Status.FECHADO);

  net.dv8tion.jda.api.EmbedBuilder eb = new net.dv8tion.jda.api.EmbedBuilder()
  .setTitle("🔒 Tryout Encerrado — FC.Arsenaly")
  .setColor(new Color(config.getEmbedColor()))
  .setDescription(
   "Tryout encerrado por " + member.getAsMention() + "\n\n" +
   "**Total inscrito:** " + tryout.getTotalInscritos() + " jogadores\n" +
   "**Avaliador:** " + tryout.getAvaliadorNome() + "\n" +
   "**Formação:** " + tryout.getFormacao().display + "\n" +
   "**Tipo:** " + (tryout.isAvaliativa() ? "⭐ Avaliativa" : "⚽ Não Avaliativa")
  )
  .setImage(config.getGifUrl())
  .setFooter("FC.Arsenaly • Vivian Hugo")
  .setTimestamp(Instant.now());

  event.editMessageEmbeds(eb.build())
  .setComponents()
  .queue();

  tryoutManager.remove(channelId);
  logger.info("🔒 Tryout fechado por {}", member.getEffectiveName());
 }
}