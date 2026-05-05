package com.vivian.bot.commands;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommandRegistrar {

 private static final Logger logger = LoggerFactory.getLogger(CommandRegistrar.class);

 public static void register(JDA jda, String guildId) {
  Guild guild = jda.getGuildById(guildId);
  if (guild == null) {
   logger.error("❌ Guild não encontrada: {}", guildId);
   return;
  }

  guild.updateCommands().addCommands(

  Commands.slash("criar-try", "⚽ Cria um novo tryout")
  .addOptions(
   new OptionData(OptionType.STRING, "horario", "Horário do tryout (ex: 20:00)", true),
   new OptionData(OptionType.STRING, "formacao", "Formação", true)
   .addChoice("4-3-3", "F433")
   .addChoice("4-4-2", "F442")
   .addChoice("3-5-2", "F352")
   .addChoice("3-2-1 (7v7)", "F321")
   .addChoice("2-3-1 (7v7)", "F231")
   .addChoice("2-2-2 (7v7)", "F222")
   .addChoice("3-1-2 (7v7)", "F312"),
   new OptionData(OptionType.INTEGER, "minimo", "Mínimo de jogadores (padrão: 7)", false),
   new OptionData(OptionType.BOOLEAN, "avaliativa", "Se é avaliativa para ranking (padrão: true)", false),
   new OptionData(OptionType.BOOLEAN, "goleirobot", "Ativar opção de goleiro bot (padrão: false)", false)
  ),

  Commands.slash("inscrever", "📝 Se inscreve em uma posição no tryout")
  .addOptions(
   new OptionData(OptionType.STRING, "posicao", "Sua posição", true)
   .addChoice("🥅 Goleiro", "GOLEIRO")
   .addChoice("🤖 Goleiro Bot", "GOLEIRO_BOT")
   .addChoice("🛡️ Zagueiro", "ZAGUEIRO")
   .addChoice("⬅️ Lateral", "LATERAL")
   .addChoice("🔄 Meia", "MEIA")
   .addChoice("⚡ Ponta", "PONTA")
   .addChoice("🎯 CF", "CF")
  ),

  Commands.slash("fechar-try", "🔒 Fecha o tryout atual (Staff)"),

  Commands.slash("pontos", "➕ Dá pontos a um jogador (Avaliador)")
  .addOptions(
   new OptionData(OptionType.USER, "jogador", "Jogador que receberá os pontos", true),
   new OptionData(OptionType.INTEGER, "quantidade", "Quantidade de pontos", true)
  ),

  Commands.slash("rank", "📊 Vê o rank de um jogador")
  .addOptions(
   new OptionData(OptionType.USER, "jogador", "Jogador (deixe vazio para ver o seu)", false)
  ),

  Commands.slash("formacao", "🔄 Altera a formação do tryout ativo (Staff)")
  .addOptions(
   new OptionData(OptionType.STRING, "formacao", "Nova formação", true)
   .addChoice("4-3-3", "F433")
   .addChoice("4-4-2", "F442")
   .addChoice("3-5-2", "F352")
   .addChoice("3-2-1 (7v7)", "F321")
   .addChoice("2-3-1 (7v7)", "F231")
   .addChoice("2-2-2 (7v7)", "F222")
   .addChoice("3-1-2 (7v7)", "F312")
  ),

  Commands.slash("ranking", "🏆 Vê o ranking geral de jogadores")

  ).queue(
   cmds -> logger.info("✅ {} comandos registrados!", cmds.size()),
   err -> logger.error("❌ Erro ao registrar comandos: {}", err.getMessage())
  );
 }
}