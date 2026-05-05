package com.vivian.bot.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BotConfig {

 private static final Logger logger = LoggerFactory.getLogger(BotConfig.class);
 private static BotConfig instance;
 private final Dotenv dotenv;

 private BotConfig() {
  this.dotenv = Dotenv.configure().ignoreIfMissing().ignoreIfMalformed().load();
  logger.info("✅ Configurações carregadas!");
 }

 public static BotConfig getInstance() {
  if (instance == null) instance = new BotConfig();
  return instance;
 }

 public String getBotToken() { return getRequired("BOT_TOKEN"); }
 public String getGuildId() { return getRequired("GUILD_ID"); }
 public String getTryoutChannelId() { return getRequired("TRYOUT_CHANNEL_ID"); }
 public String getRankChannelId() { return getRequired("RANK_CHANNEL_ID"); }
 public String getStaffRoleId() { return getRequired("STAFF_ROLE_ID"); }

 // Cargos de Rank (retorna null se nao configurado)
 public String getRankFRoleId() { return dotenv.get("RANK_F_ROLE_ID"); }
 public String getRankERoleId() { return dotenv.get("RANK_E_ROLE_ID"); }
 public String getRankDRoleId() { return dotenv.get("RANK_D_ROLE_ID"); }
 public String getRankCRoleId() { return dotenv.get("RANK_C_ROLE_ID"); }
 public String getRankBRoleId() { return dotenv.get("RANK_B_ROLE_ID"); }
 public String getRankARoleId() { return dotenv.get("RANK_A_ROLE_ID"); }

 public String getGifUrl() { return get("GIF_URL", "https://i.imgur.com/ASXgCRy.gif"); }

 public int getEmbedColor() {
  try { return Integer.parseInt(get("EMBED_COLOR", "8B00FF"), 16); }
  catch (NumberFormatException e) { return 0x8B00FF; }
 }

 private String getRequired(String key) {
  String v = dotenv.get(key);
  if (v == null || v.isBlank() || false)
   throw new IllegalStateException("Configure: " + key + " no .env");
  return v;
 }

 private String get(String key, String def) {
  String v = dotenv.get(key);
  return (v == null || v.isBlank()) ? def : v;
 }
}