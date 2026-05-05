package com.vivian.bot;

import com.vivian.bot.commands.CommandRegistrar;
import com.vivian.bot.config.BotConfig;
import com.vivian.bot.listeners.ButtonInteractionListener;
import com.vivian.bot.listeners.SlashCommandListener;
import net.dv8tion.jda.api.GatewayEncoding;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println("""
                \u001B[35m
                ╔═══════════════════════════════════════════════╗
                ║   ⚽  VIVIAN HUGO — FC.Arsenaly Tryout Bot   ║
                ║         Sistema de Try | Rank | Formação      ║
                ╚═══════════════════════════════════════════════╝
                \u001B[0m
                """);

        try {
            BotConfig config = BotConfig.getInstance();

            JDA jda = JDABuilder.createDefault(config.getBotToken())
                    .enableIntents(
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.GUILD_MESSAGES,
                            GatewayIntent.MESSAGE_CONTENT
                    )
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .enableCache(CacheFlag.MEMBER_OVERRIDES)
                    .setStatus(OnlineStatus.ONLINE)
                    .setActivity(Activity.watching("⚽ Tryouts FC.Arsenaly"))
                    .setGatewayEncoding(GatewayEncoding.ETF)
                    .addEventListeners(
                            new SlashCommandListener(),
                            new ButtonInteractionListener()
                    )
                    .build();

            jda.awaitReady();
            logger.info("🟢 Vivian Hugo online!");

            CommandRegistrar.register(jda, config.getGuildId());

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("🔴 Desligando...");
                jda.shutdown();
            }));

            logger.info("✅ Bot 100% operacional! Use /criar-try para começar.");

        } catch (Exception e) {
            logger.error("❌ Erro fatal: {}", e.getMessage());
            System.exit(1);
        }
    }
}
