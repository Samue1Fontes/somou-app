<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Logo Somou?" width="112" height="112" />

# Somou?

**Somador inteligente e lista de compras nativo Android — rápido, preciso e 100% offline.**

[![Versão](https://img.shields.io/badge/versao-1.0.0-050506?style=for-the-badge)](https://github.com/Samue1Fontes/somou-app/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-2025.12.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material 3](https://img.shields.io/badge/Material_3-Design-FF6200?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)

[![Android](https://img.shields.io/badge/Android-API_24_a_36-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?style=flat-square&logo=gradle&logoColor=white)](https://gradle.org/)
[![JDK](https://img.shields.io/badge/JDK-17_Temurin-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Docker](https://img.shields.io/badge/Docker-Build_Ready-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![Testes](https://img.shields.io/badge/Testes-17_passing-25A162?style=flat-square&logo=junit5&logoColor=white)](https://junit.org/junit4/)
[![Offline](https://img.shields.io/badge/Rede-0_permissoes-8E63EB?style=flat-square)](#privacidade-e-confiança)
[![APK Release](https://img.shields.io/badge/APK_Release-1.5_MB-FF6200?style=flat-square)](#como-executar)

</div>

---

## O problema (e por que o Somou? existe)

Somar compras ou orçamentos na calculadora comum do celular falha sempre nos mesmos três pontos:

- **Perdeu a conta:** se o app fecha sem querer, o total desaparece e é preciso conferir tudo de novo.
- **Valores anônimos:** você vê uma sequência de números, mas não sabe a que produto cada valor pertence — então não consegue remover um item que ficou caro.
- **Sem visão por categoria:** não dá para saber quanto está saindo em cada tipo de item (como carnes, bebidas ou limpeza) antes de chegar ao caixa.

O **Somou?** foi criado como um produto focado em resolver exatamente isso, em qualquer mercado, loja, comércio ou orçamento: **abrir e somar na hora**, com uma mão só, sem cadastro, sem internet e sem distrações.

---

## Funcionalidades

- **Teclado estilo maquininha (POS):** digite apenas os números (`1847` → `R$ 18,47`), com teclas `00`, `⌫`, `Limpar`, seletor de quantidade e botão **`+ Adicionar`** sempre ativo na base da tela.
- **Agrupamento inteligente (nome opcional):**
  - Só o preço é obrigatório; itens sem nome entram soltos e nunca se agrupam entre si.
  - Mesmo nome, mesmo grupo — ignorando maiúsculas, acentos, espaços extras e plurais comuns do português (`Frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`, `maçã`/`macas`), preservando palavras invariáveis (`lápis`, `gás`, `arroz`).
  - Sugere nomes parecidos enquanto você digita (ex.: *Frango* ao digitar *Frango 1*), sem juntar automaticamente.
  - Após adicionar, o grupo é **desselecionado automaticamente** para evitar lançar o próximo item no lugar errado.
- **Cards sem redundância + controle estilo iFood:**
  - Preço único: controle **`[ 🗑️ / − | qty | + ]`** direto no card fechado.
  - Múltiplos preços: resumo compacto (`X valores • Y un.`); ao expandir, cada valor tem edição, controle de quantidade e botão **`+ Outro valor`**.
  - Segure e arraste para reordenar os grupos — a ordem é persistida automaticamente.
- **Pilha viva e feedback sem poluição:**
  - O item mais novo entra sempre no topo, com **auto-scroll suave** e destaque discreto.
  - **Política zero-toast para ações comuns:** tocar em `+ Adicionar` com `R$ 0,00` dispara apenas um tremor leve, flash discreto na borda e pulso tátil firme.
  - **Desfazer (Snackbar)** reservado para ações críticas: remover item ou grupo, limpar a lista ou iniciar uma nova lista.
- **Histórico permanente offline:**
  - **`Nova lista`** salva a lista atual (se não estiver vazia) no **Histórico** e inicia outra zerada.
  - Consulte listas antigas em modo leitura com grupos, itens e subtotais — e apague quando quiser.
- **Barra essencial e menu limpo:**
  - Topo: **`Somou?`** · **Histórico** · **Limpar lista** (com confirmação) · **Claro/Escuro** · **`⋮`**.
  - Menu **`⋮`**: **Nova lista**, **Temas**, **Ajuda** (guia em 5 passos) e **Política de Privacidade**.
- **Precisão financeira:** todos os cálculos e registros usam **centavos inteiros (`Long`)** (sem erros de ponto flutuante) e exibição com **numerais tabulares (`tnum`)**.
- **Retorno tátil calibrado:** resposta háptica firme ao teclar, somar, alterar quantidades e reordenar itens.

---

## Identidade visual

Símbolo proprietário **`?+`** em **fundo branco puro `#FFFFFF`**, interrogação **laranja `#FF6200`** e **`+` preto `#111114`** — com ícone adaptativo, fallbacks legados (`mdpi`–`xxxhdpi`) e camada `monochrome` para Android 13+.

Na abertura do app, uma splash branca (`#FFFFFF` desde o primeiro frame no Android 12+, mesmo com o celular em modo escuro) traz uma coreografia fluida e viva (`~2,2s`, 100% na GPU): o **`?+`** entra com mola, inclinação curiosa e onda laranja; o **`+`** preto gira e se fecha em um ponto preto com *pop* e pulo simpático do **`?`**; depois o **`?`** desliza para a direita enquanto as letras de **`Somou`** sobem em cascata com kerning nativo antes de um *lift & fade* suave para o app.

### 5 temas curados (Claro e Escuro)

O app inicia no **Modo Claro (ASIIMOV)** e salva automaticamente sua escolha de paleta e modo (`Claro` ou `Escuro`) com transição suave via GPU:

| Tema | Modo | Fundo | Superfície | Destaque (CTA) | Texto principal |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **ASIIMOV** *(padrão)* | Claro | `#F6F6F8` | `#FFFFFF` | `#EB5E0B` | `#111114` |
| | Escuro | `#0F1013` | `#17181D` | `#E86C24` | `#F4F4F6` |
| **Obsidian** | Claro | `#F7F6FB` | `#FFFFFF` | `#6D28D9` | `#15131E` |
| | Escuro | `#0F0E14` | `#171620` | `#8E63EB` | `#F5F4F8` |
| **Monocromático** | Claro | `#F5F5F5` | `#FFFFFF` | `#141416` | `#0E0E10` |
| | Escuro | `#0B0B0D` | `#151518` | `#F4F4F6` | `#FFFFFF` |
| **Ardósia** | Claro | `#F4F6F9` | `#FFFFFF` | `#2563EB` | `#121A24` |
| | Escuro | `#0E1217` | `#161C23` | `#4B83E8` | `#F2F5F9` |
| **Esmeralda** | Claro | `#F5F7F6` | `#FFFFFF` | `#0F8A5F` | `#111917` |
| | Escuro | `#0E1211` | `#161B19` | `#239E73` | `#F3F7F5` |

---

## Privacidade e confiança

- **100% offline por design:** o `AndroidManifest.xml` **não solicita permissão `INTERNET`** (apenas `VIBRATE` para feedback tátil).
- **Zero coleta de dados:** sem login, sem cadastro, sem anúncios, sem SDKs de analytics ou telemetria.
- **Armazenamento permanente no aparelho:** listas, itens, ordenação e histórico ficam salvos em banco **Room SQLite (`somou.db` v2)** — e não em cache temporário. Preferências de tema ficam em **DataStore Preferences**.

---

## Arquitetura

Padrão **MVVM + Unidirectional Data Flow (UDF)**, injeção de dependência com **Dagger Hilt** (via KSP) e camada `domain` em **Kotlin puro** (sem dependência do Android SDK):

```text
+-----------------------------------+   eventos    +-----------------------------------+
|            Compose UI             | -----------> |            ViewModels             |
| (Cart, History, Detail, Sheets)   | <----------- | Cart · History · Theme (StateFlow)|
+-----------------------------------+   UiState    +-----------------+-----------------+
                                                                     |
                             +---------------------------------------+---------------------------------------+
                             v                                       v                                       v
            +---------------------------------+    +---------------------------------+    +---------------------------------+
            |         Domain (puro)           |    |     RoomShoppingRepository      |    |    DataStoreThemeRepository     |
            | CartGrouper · CurrencyFormatter |    |   Room SQLite v2 (somou.db)     |    |     DataStore Preferences       |
            |         NameNormalizer          |    |  entidades · DAO · MIGRATION    |    |     paleta e claro/escuro       |
            +---------------------------------+    +---------------------------------+    +---------------------------------+
                                                     ▲                                      ▲
                                                     └────────── injetado via Hilt ─────────┘
```

---

## Estrutura de pastas

```text
somou-app/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   ├── schemas/                             # Schemas exportados do Room
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Apenas permissão VIBRATE (0 rede)
│       │   ├── java/com/somou/app/
│       │   │   ├── MainActivity.kt
│       │   │   ├── SomouApplication.kt
│       │   │   ├── di/                      # DatabaseModule, PreferencesModule, RepositoryModule
│       │   │   ├── domain/
│       │   │   │   ├── model/               # CartModels, ThemeModels
│       │   │   │   ├── repository/          # ShoppingRepository, ThemeRepository
│       │   │   │   └── util/                # CartGrouper, CurrencyFormatter, NameNormalizer
│       │   │   ├── data/
│       │   │   │   ├── local/               # SomouDatabase, dao/ShoppingDao, entity/Entities
│       │   │   │   ├── preferences/         # DataStoreThemeRepository
│       │   │   │   └── repository/          # RoomShoppingRepository
│       │   │   └── ui/
│       │   │       ├── components/          # CartGroupCard, EditDialogs, InfoSheets, NameBar,
│       │   │       │                        # NumpadPanel, SomouBrand, ThemePickerSheet
│       │   │       ├── screen/              # CartScreen, HistoryScreen, HistoryDetailScreen
│       │   │       ├── theme/               # Shape, SomouPalettes, SomouTheme,
│       │   │       │                        # ThemeTransitionContainer, Type
│       │   │       ├── util/                # SomouHaptics
│       │   │       └── viewmodel/           # CartViewModel, HistoryViewModel, ThemeViewModel
│       │   └── res/
│       │       ├── drawable/                # Fundo branco (#FFFFFF) e ícone transparente do splash Android 12+
│       │       ├── drawable-nodpi/          # Camadas ?+ (foreground, mono e marcas do splash)
│       │       ├── mipmap-anydpi-v26/       # Ícones adaptativos + monocromático (Android 13+)
│       │       ├── mipmap-*/                # Fallbacks PNG (mdpi a xxxhdpi)
│       │       └── values*/                 # strings.xml e temas brancos (values, night, v31, night-v31)
│       └── test/java/com/somou/app/domain/
│           ├── model/ThemeModelsTest.kt
│           └── util/ (CartGrouperTest, CurrencyFormatterTest, NameNormalizerTest)
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── Dockerfile
├── docker-compose.yml
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

---

## Como executar

### Com Docker (recomendado — sem Android Studio)

Pré-requisitos: **Docker** e **Docker Compose**.

```bash
# Testes unitários + APK leve de Release (~1,5 MB, com R8 e shrinkResources)
docker compose run --rm release

# Testes unitários + APK de debug
docker compose run --rm android

# Apenas testes unitários
docker compose run --rm test

# Apenas APK de debug
docker compose run --rm build

# Android Lint
docker compose run --rm lint
```

### Localmente (sem Docker)

Com **JDK 17** e **Android SDK** (`platforms;android-36`, `build-tools;36.0.0`, `platform-tools`) configurados em `ANDROID_HOME`:

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
./gradlew lintDebug
```

### Sobre o tamanho do APK (`Release` vs. `Debug`)

O APK de **debug** (`~20 MB`) inclui símbolos de depuração e recursos sem otimização. O build de **release** aplica **R8**, `isShrinkResources = true`, filtro de idioma (`pt`/`pt-rBR`) e exclusão de metadados desnecessários, gerando **`somou-1.0.0.apk` com `1,5 MB`** — redução de **~92,5%**.

```text
app/build/outputs/apk/release/somou-1.0.0.apk   # 1,5 MB (recomendado para instalar no celular)
```

> **Nota de assinatura:** para facilitar a instalação direta em aparelhos pessoais, o build `release` usa temporariamente a assinatura padrão de debug. Antes de publicar na Google Play, configure uma keystore própria de produção.

---

## Testes automatizados

A suíte unitária (**17 testes JVM**) valida as regras de negócio críticas em Kotlin puro:

- **`NameNormalizerTest` (7 testes):** chaves nulas para nomes vazios, normalização de caixa/acentos/espaços, plurais do português (`frango`/`frangos`, `pão`/`pães`, `limão`/`limões`, `pastel`/`pastéis`), preservação de palavras invariáveis (`lápis`, `gás`, `arroz`), não fusão automática de nomes distintos (`Frango 1` vs `Frango`) e sugestões inteligentes sem auto-merge.
- **`CartGrouperTest` (3 testes):** subtotais e total exatos, modos de preço único/múltiplo, preferência explícita de preço fixo e ordenação personalizada, além da garantia de que itens sem nome nunca se agrupam.
- **`CurrencyFormatterTest` (5 testes):** entrada POS centavo a centavo (`00`, `⌫`), parsing de strings brasileiras e com ponto, e aritmética inteira em centavos sem erro de ponto flutuante.
- **`ThemeModelsTest` (2 testes):** inicialização padrão no modo claro com **ASIIMOV** e migração segura de nomes legados para as 5 paletas atuais.

---

## Stack

| Tecnologia | Versão | Uso |
| :--- | :--- | :--- |
| **Kotlin** | `2.2.21` | Linguagem principal |
| **Jetpack Compose BOM** | `2025.12.01` | UI declarativa nativa |
| **Material Design 3** | via BOM | Design system e ícones |
| **Dagger Hilt** | `2.57.1` | Injeção de dependência |
| **KSP** | `2.2.21-2.0.5` | Processamento de anotações (Hilt e Room) |
| **Room** | `2.8.0` | Banco SQLite permanente (`somou.db` v2) |
| **DataStore Preferences** | `1.1.7` | Preferências de tema e modo |
| **Coroutines** | `1.10.2` | Fluxos reativos assíncronos |
| **AndroidX Core / Lifecycle / Activity** | `1.17.0` / `2.9.4` / `1.11.0` | `ViewModel`, `StateFlow` e edge-to-edge |
| **AGP / Gradle Wrapper** | `8.13.2` / `8.13` | Build com Kotlin DSL |
| **JDK** | `17` (Temurin) | Runtime de compilação |
| **JUnit** | `4.13.2` | Testes unitários JVM |
| **Android SDK** | `min 24` · `target 36` · `compile 36` | Android 7.0+ |

---

Desenvolvido por **[Samue1Fontes](https://github.com/Samue1Fontes)**
