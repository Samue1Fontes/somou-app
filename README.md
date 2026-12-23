# Somou?

Calculadora de feira mobile em **Kotlin + Jetpack Compose**, 100% offline, leve e intuitiva para usar com uma mão enquanto você coloca os produtos no carrinho.

## Destaques técnicos e de UX
- **Arquitetura:** MVVM + UDF (`StateFlow` + `collectAsStateWithLifecycle`)
- **Injeção de dependência:** Dagger Hilt (`2.57.1`) com KSP (`2.2.21-2.0.5`)
- **Persistência permanente:** Room SQLite v2 (`somou.db` com `MIGRATION_1_2` para modo de preço e ordem dos grupos) + DataStore Preferences
- **Total sempre no topo:** cartão principal com valor em numerais tabulares (`tnum`), contagem de unidades e desfazer rápido
- **Preço fixo vs. variável:**
  - **Fixo** (ex.: sabonete): controle estilo **iFood** (`[ 🗑️ / − | 1 | + ]`) direto no card para somar/tirar unidades sem redigitar
  - **Variável** (ex.: frango por bandeja): botão `+ Preço` para lançar cada etiqueta no mesmo grupo
  - Modo inferido automaticamente e alternável com 1 toque dentro do grupo
- **Segurar e arrastar (drag & drop):** reordene os grupos livremente e a ordem fica salva no Room
- **Teclado POS vivo e tátil:** dígitos com animação de mola, pulso no preço, **vibração real** (`KEYBOARD_TAP` + `VibrationEffect`) e rótulos humanos (**Adicionar** e **Limpar**)
- **5 temas harmonizados (Claro + Escuro):** inicia sempre no modo **Claro** (`Azimov`), com botão direto de Claro/Escuro na barra superior e menu de **Temas** nos três pontinhos (`Azimov`, `Obsidian`, `Monocromático`, `Feira Verde` e `Chocolate Truffle`)
- **Agrupamento inteligente:** ignora caixa, acentos, espaços extras e plurais comuns do português (`frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`) e sugere nomes parecidos sem misturar automaticamente
- **Desfazer completo:** pilha de undo via Snackbar para adicionar, editar, renomear, remover, limpar e iniciar nova feira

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
