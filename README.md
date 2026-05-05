# Vivian Hugo — FC.Arsenaly Tryout Bot

Bot Discord automatizado para gerenciamento de tryouts do time FC.Arsenaly.

## Recursos

- Sistema de inscrição em tryouts via buttons
- Gerenciamento de jogadores e histórico
- Comandos de slash para administração
- Embeds personalizados para announcements
- Persistência de dados em JSON

## Tecnologias

- **Java 25**
- **JDA 5.0** — Discord API
- **Maven** — Gerenciamento de dependências
- **dotenv-java** — Variáveis de ambiente
- **Gson** — Serialização JSON

## Configuração

1. Clone o repositório
2. Crie um arquivo `.env` na raiz:

```env
BOT_TOKEN=seu_token_aqui
GUILD_ID=seu_guild_id
```

3. Compile e rode:

```bash
mvn clean package
java -jar target/vivian-hugo-bot-1.0.0.jar
```

## Deploy

O bot está configurado para deploy na Discloud via `discloud.config`.

## Licença

MIT License
