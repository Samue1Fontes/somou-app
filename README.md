# Somou?

Calculadora de feira mobile em **Kotlin + Jetpack Compose**, 100% offline, projetada para uso com uma mão enquanto você coloca os produtos no carrinho.

## Destaques técnicos
- **Arquitetura:** MVVM + UDF (`StateFlow` + `collectAsStateWithLifecycle`)
- **Injeção de dependência:** Dagger Hilt (`2.57.1`) com KSP (`2.2.21-2.0.5`)
- **Persistência permanente:** Room SQLite (`somou.db`, fora do cache) + DataStore Preferences (`somou_preferences`)
- **Cálculo exato:** todos os valores em centavos (`Long`) + numerais tabulares (`tnum`)
- **Teclado POS (maquininha):** digitação contínua em centavos (`1847` → `R$ 18,47`), `00`, `⌫`, seletor de quantidade e botão `+ Somar` na zona do polegar
- **Agrupamento inteligente:** caixa, acentos, espaços extras e plurais comuns do português (`frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`), além de sugestões de nomes parecidos sem misturar automaticamente
- **Desfazer completo:** pilha de undo via Snackbar para somar, editar, renomear, remover unidade/grupo, limpar e iniciar nova feira
- **15 temas harmonizados (Claro + Escuro):**
  - Padrão automático: **Azimov** (claro) e **Obsidian** (escuro) do Gera Senha
  - Todas as 15 paletas possuem modo claro e escuro coerentes, com transição GPU via `ThemeTransitionContainer`

## Como rodar testes e gerar o APK (Docker)
Não precisa instalar Java nem Android SDK na máquina — o projeto inclui `Dockerfile` e `docker-compose.yml` no mesmo padrão do Gera Senha:

```bash
# Rodar testes unitários + gerar APK de debug
docker compose run --rm android

# Apenas testes unitários
docker compose run --rm test

# Apenas lint
docker compose run --rm lint
```

Ou localmente com JDK 17 + Android SDK 36:

```bash
./gradlew testDebugUnitTest assembleDebug
```

O APK de debug será gerado em `app/build/outputs/apk/debug/somou.apk`.
