# Somou?

Somador rápido e lista inteligente em **Kotlin + Jetpack Compose** — **100% offline**, leve e direto ao ponto para qualquer mercado, loja, comércio ou orçamento.

## Por que o Somou? existe?
A calculadora comum perde o total se fechar, não mostra a que produto cada valor pertence e não agrupa gastos por tipo. O **Somou?** resolve isso sem cadastro, sem internet e com uso confortável com uma mão.

## Funcionalidades
- **Teclado estilo maquininha (POS):** digite apenas os números (`1847` → `R$ 18,47`), com `00`, `⌫`, `Limpar`, seletor de quantidade e botão **`+ Adicionar`** sempre ativo.
- **Agrupamento inteligente (nome opcional):**
  - Ignora maiúsculas, acentos, espaços extras e plurais comuns do português (`frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`, `maçã`/`macas`).
  - Itens sem nome nunca se agrupam entre si.
  - Sugere nomes parecidos enquanto você digita, sem juntar sozinho.
  - Após adicionar, o grupo é **desselecionado automaticamente** para evitar misturar o próximo item por engano.
- **Cards sem redundância:**
  - Preço único: controle **`[ 🗑️ / − | qty | + ]`** direto no card fechado.
  - Múltiplos preços: resumo compacto (`2 valores • 5 un.`); ao expandir, cada preço tem seu próprio controle, edição e ação **`+ Outro valor`**.
  - Segure e arraste para reordenar — a ordem fica salva automaticamente.
- **Pilha viva e sem poluição visual:**
  - O item mais novo entra sempre no topo, com **auto-scroll suave** e destaque discreto.
  - Sem toasts em ações comuns: tocar em `Adicionar` com `R$ 0,00` faz apenas um tremor leve com borda vermelha e pulso tátil.
  - Snackbar com **`Desfazer`** apenas em ações críticas (remover item/grupo, limpar lista ou iniciar nova lista).
- **Histórico offline + menu essencial:**
  - Barra superior: **Histórico** · **Limpar lista** (com confirmação) · **Claro/Escuro** · **`⋮`**.
  - Menu **`⋮`**: **Nova lista** (salva a atual no Histórico e abre outra zerada), **Temas**, **Ajuda** (passo a passo) e **Política de Privacidade**.
- **5 temas modernos (Claro + Escuro, iniciando no Claro):**
  - **ASIIMOV** *(padrão)* — branco/preto clean + laranja equilibrado
  - **Obsidian** — grafite + roxo suave
  - **Monocromático** — alto contraste preto e branco
  - **Ardósia** — cinza arquitetural + azul aço
  - **Esmeralda** — neutro + verde confortável

## Identidade visual
- Ícone oficial **`?+`** em fundo preto `#050506`, interrogação laranja `#FF6200` e `+` branco `#FFFFFF` (adaptativo, legados `mdpi`–`xxxhdpi` e `monochrome` para Android 13+).
- Animação de abertura (~`2,1s`): o ícone surge centralizado com o `+` girando `90°`, depois desliza para a direita revelando **`Somou`** em branco bold.

## Arquitetura e stack
- **UI:** Kotlin `2.2.21` + Jetpack Compose (`BOM 2025.12.01`) + Material 3
- **Estado:** MVVM + Unidirectional Data Flow (`StateFlow` + `collectAsStateWithLifecycle`)
- **Injeção de dependência:** Dagger Hilt `2.57.1` com KSP `2.2.21-2.0.5`
- **Persistência permanente:** Room SQLite v2 (`somou.db` com `MIGRATION_1_2`) + DataStore Preferences
- **Precisão:** todos os valores armazenados em centavos (`Long`) + numerais tabulares (`tnum`)
- **Offline real:** o `AndroidManifest.xml` não solicita permissão `INTERNET`

## Como gerar um APK leve (Release vs. Debug)
O APK de **debug** (`~20 MB`) fica grande porque inclui símbolos de depuração e todos os ícones/recursos sem otimização.

Para instalar no celular com tamanho reduzido, gere o build de **release** (com R8, `isShrinkResources = true` e filtro de idioma `pt`/`pt-rBR`):

```bash
# Limpar, rodar testes e gerar APK leve de release (~1,5 MB)
docker compose run --rm release
```

O APK otimizado sai em:
`app/build/outputs/apk/release/somou-1.0.0.apk`

*(No momento o build `release` usa a assinatura padrão de debug para facilitar instalação direta no seu aparelho. Antes de publicar na Google Play, substitua por uma keystore própria.)*

### Outros comandos úteis (Docker)
```bash
# Testes unitários + APK de debug
docker compose run --rm android

# Apenas testes unitários
docker compose run --rm test

# Apenas lint
docker compose run --rm lint
```

Ou localmente com JDK 17 + Android SDK 36:
```bash
./gradlew clean testDebugUnitTest assembleRelease
```

## Estrutura de pastas
```text
app/src/main/java/com/somou/app/
├── di/        # Módulos Hilt (Room, DataStore, repositórios)
├── domain/    # Modelos, contratos, cálculo em centavos, normalização e agrupamento
├── data/      # Room v2 (entidades, DAO, migração), DataStore e repositórios
└── ui/        # Telas, componentes, tema (5 paletas claro/escuro), hápticos e ViewModels
```
