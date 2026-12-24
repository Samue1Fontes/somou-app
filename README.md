# Somou?

Somador rápido e lista de compras inteligente em **Kotlin + Jetpack Compose** — 100% offline, serve para qualquer mercado, loja, comércio ou orçamento.

## Destaques
- **Identidade visual Somou?:** wordmark bold preto com ponto de interrogação laranja vibrante (`#FF5F00`), novo ícone adaptativo e animação de abertura rápida (~700 ms).
- **Arquitetura:** MVVM + UDF (`StateFlow` + `collectAsStateWithLifecycle`)
- **Injeção de dependência:** Dagger Hilt (`2.57.1`) com KSP (`2.2.21-2.0.5`)
- **Persistência permanente:** Room SQLite v2 (`somou.db` com `MIGRATION_1_2` preservando modo de preço e ordem manual dos grupos ao renomear) + DataStore Preferences
- **Total sempre visível no topo:** valor em numerais tabulares (`tnum`), contagem de unidades e desfazer rápido
- **Preço fixo vs. preços diferentes:**
  - **Mesmo preço:** controle estilo **iFood** (`[ 🗑️ / − | 1 | + ]`) direto no card
  - **Preços diferentes:** botão **`+ Novo valor`** que já seleciona o grupo e destaca o campo de preço
  - Alternância em 1 toque dentro do card expandido
- **Segurar e arrastar (drag & drop):** reordene grupos e itens livremente, com ordem salva no banco
- **Botão `+ Adicionar` sempre vivo e vibração firme:** nunca fica apagado; ao tocar com zero, faz um pulso/tremor sutil e orienta o usuário. Teclas com retorno tátil real (`VibrationEffect` calibrado)
- **5 temas modernos (Claro + Escuro), iniciando no modo Claro:**
  - **ASIIMOV** *(padrão)* — branco/preto clean + laranja vibrante
  - **Obsidian** — grafite profundo + roxo elétrico
  - **Monocromático** — alto contraste preto e branco
  - **Industrial** — concreto arquitetural + vermelho sinal
  - **Esmeralda** — neutro fintech + verde vibrante
- **Agrupamento inteligente:** ignora caixa, acentos, espaços extras e plurais comuns do português (`frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`) e sugere nomes parecidos sem misturar sozinho

## Como rodar testes, lint e gerar o APK (Docker)
```bash
# Testes unitários + APK de debug
docker compose run --rm android

# Apenas testes unitários
docker compose run --rm test

# Apenas lint
docker compose run --rm lint
```

O APK de debug é gerado em `app/build/outputs/apk/debug/somou.apk`.
