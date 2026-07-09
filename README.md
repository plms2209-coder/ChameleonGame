# 🦎 Jogo do Camaleão — App Android (Kotlin + Jetpack Compose)

Projeto completo, modularizado e pronto para compilar. O build é feito via
Android Studio ou GitHub Actions (veja `.github/workflows/build-apk.yml`).

## ✨ Funcionalidades

- 4 a 10 jogadores
- **Número de camaleões configurável**: de 0 até (jogadores - 1). Com mais de
  1 camaleão, a votação acontece em rodadas sequenciais — uma por camaleão a
  ser descoberto
- **Configurações**: alternar modo claro/escuro e ativar/desativar temas
  (ao menos 1 tema precisa ficar ativo)
- **Temas personalizados**: crie seus próprios temas com suas palavras,
  direto no app
- Persistência de preferências (tema, temas ativos/desativados, temas
  personalizados) entre sessões via SharedPreferences
- Distribuição de papéis "passa-três" com modal seguro
- Cronômetro progressivo durante a rodada
- Placar acumulado entre rodadas

## Como gerar o APK

### Opção 1 — Android Studio
1. Abra o Android Studio → **Open** → selecione a pasta `ChameleonGame`
2. Aguarde o Gradle sincronizar
3. **Build → Build Bundle(s) / APK(s) → Build APK(s)**
4. APK em `app/build/outputs/apk/debug/app-debug.apk`

### Opção 2 — GitHub Actions (feito pelo celular)
Se você já tem o projeto no GitHub, basta atualizar os arquivos (substituir
os que mudaram) e mandar um novo commit. O workflow em
`.github/workflows/build-apk.yml` builda automaticamente a cada push na
branch `main`. Baixe o APK em **Actions → [execução] → Artifacts**.

Se estiver usando Termux para enviar as mudanças:
```bash
cd ~/storage/downloads/ChameleonGame   # ajuste o caminho se necessário
git config --global --add safe.directory $(pwd)
git add .
git commit -m "adiciona configurações, multi-camaleão e temas personalizados"
git push
```

## Estrutura do projeto

```
ChameleonGame/
├── app/src/main/java/com/chameleon/game/
│   ├── MainActivity.kt
│   ├── data/
│   │   └── SettingsStore.kt         # persistência (SharedPreferences)
│   ├── model/
│   │   ├── Player.kt
│   │   └── GameData.kt              # temas padrão (5 temas x 6 palavras)
│   ├── viewmodel/
│   │   └── GameViewModel.kt         # toda a lógica e estado do jogo
│   └── ui/
│       ├── theme/                   # cores (claro/escuro), tipografia
│       ├── components/
│       │   └── PlayerAvatar.kt      # avatar circular reutilizável
│       └── screens/
│           ├── SetupScreen.kt              # jogadores + nº de camaleões
│           ├── SettingsScreen.kt           # tema claro/escuro + temas
│           ├── CustomThemeScreen.kt        # criar tema personalizado
│           ├── RoleDistributionScreen.kt   # passa-três
│           ├── RoundScreen.kt              # cronômetro
│           ├── VotingScreen.kt             # rodadas de votação
│           └── ResultScreen.kt             # placar e revelação
├── app/build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Regras de pontuação

- A cada rodada de votação (uma por camaleão configurado):
  - **Acerto** (grupo aponta um camaleão real): todos os jogadores que não
    são camaleões ganham **+1 ponto**
  - **Erro** (grupo aponta um inocente): cada camaleão ainda não descoberto
    ganha **+2 pontos**
- Com **0 camaleões**, a rodada não gera pontuação — é só para curtir o tema

## Personalizando

- **Adicionar temas padrão**: edite `model/GameData.kt`
- **Ajustar pontuação**: lógica em `GameViewModel.confirmVote()`
- **Cores**: `ui/theme/Color.kt`

## Requisitos mínimos
- Android Studio Koala ou mais recente
- minSdk 24 (Android 7.0+)
- Kotlin 1.9.24 / Compose BOM 2024.06.00
