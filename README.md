# 🔍 HTML Analyzer — Teste Técnico Axur

> **Programa Java que encontra o texto no nível mais profundo da estrutura HTML de uma página web.**

[![Java](https://img.shields.io/badge/Java-JDK_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Status](https://img.shields.io/badge/Status-✅_Completo-brightgreen?style=for-the-badge)]()
[![Bônus](https://img.shields.io/badge/Bônus-🎯_Implementado-blueviolet?style=for-the-badge)]()

---

## 📋 Índice

- [🎯 Objetivo](#-objetivo)
- [⚙️ Como Funciona](#️-como-funciona)
- [🗺️ Fluxo Visual](#️-fluxo-visual)
- [🏗️ Arquitetura do Código](#️-arquitetura-do-código)
- [🔬 Raio-X dos Métodos](#-raio-x-dos-métodos)
- [🧪 Testes](#-testes)
- [🚀 Compilação e Execução](#-compilação-e-execução)
- [📊 Tabela de Saídas](#-tabela-de-saídas)
- [💡 Exemplo Prático](#-exemplo-prático)
- [🛡️ Detecção de HTML Malformado (Bônus)](#️-detecção-de-html-malformado-bônus)
- [📐 Decisões de Design](#-decisões-de-design)
- [👤 Autor](#-autor)

---

## 🎯 Objetivo

A partir de uma **URL**, obter o **trecho de texto** contido no **nível mais profundo** da estrutura HTML.  
Se dois ou mais trechos estiverem no mesmo nível máximo de profundidade, o **primeiro** é retornado.

**Exemplo:** em `html > head > title`, o texto está no **nível 3** — mais profundo que `html > body` (nível 2).

---

## ⚙️ Como Funciona

O programa segue **3 etapas** principais:

```
📥 ENTRADA          ⚙️ PROCESSAMENTO          📤 SAÍDA
─────────          ────────────────          ──────
  URL  ──────►  Fetch + Parse HTML  ──────►  Texto mais profundo
                                             ou mensagem de erro
```

### Premissas do HTML

| #   | Premissa                                                                  |
| --- | ------------------------------------------------------------------------- |
| 1️⃣  | O código HTML está dividido em linhas                                     |
| 2️⃣  | Cada linha é **apenas** uma tag de abertura, fechamento **ou** texto      |
| 3️⃣  | Uma mesma linha **não** mistura tipos de conteúdo                         |
| 4️⃣  | Apenas tags com pares abertura/fechamento (sem self-closing como `<br/>`) |
| 5️⃣  | Tags de abertura **não** possuem atributos                                |

---

## 🗺️ Fluxo Visual

### 🔄 Fluxo Principal do Programa

```
┌─────────────────────────────────┐
│         🚀 main(args)           │
│   Ponto de entrada do programa  │
└──────────────┬──────────────────┘
               │
               ▼
       ┌───────────────┐     ❌ args vazio?
       │  Validar args │────────────────────► 🖨️ "URL connection error"
       └───────┬───────┘
               │ ✅
               ▼
┌──────────────────────────────┐
│   📡 fetchHtmlContent(url)   │
│  Faz requisição HTTP GET     │
│  Timeout: 5 segundos         │
└──────────────┬───────────────┘
               │
          ┌────┴────┐
          │ html =  │
          │  null?  │
          └────┬────┘
        ✅ │      │ ❌
           ▼      ▼
  🖨️ "URL       ┌──────────────────────────┐
  connection    │  🔍 findDeepestText(html) │
  error"        │  Analisa a estrutura HTML │
                └─────────────┬────────────┘
                              │
                    ┌─────────┴─────────┐
                    │  result = null?   │
                    └─────────┬─────────┘
                       ✅ │       │ ❌
                          ▼       ▼
                 🖨️ "malformed   🖨️ Texto mais
                      HTML"          profundo ✨
```

### 📡 Fluxo de Conexão HTTP (`fetchHtmlContent`)

```
┌──────────────┐
│  Recebe URL  │
└──────┬───────┘
       │
       ▼
┌──────────────────────┐
│ Cria URI + abre      │
│ HttpURLConnection    │
│ ► GET                │
│ ► connectTimeout: 5s │
│ ► readTimeout: 5s    │
└──────────┬───────────┘
           │
     ┌─────┴──────┐
     │ Status 2xx │
     │     ?      │
     └─────┬──────┘
      ❌ │     │ ✅
         ▼     ▼
   return   ┌───────────────────┐
   null     │ Lê com            │
            │ BufferedReader    │
            │ linha por linha   │
            │ ► StringBuilder   │
            └────────┬──────────┘
                     │
                     ▼
              return HTML String
```

### 🔍 Fluxo do Parser (`findDeepestText`)

```
┌──────────────────────────────────────┐
│          Para cada linha:            │
│  ┌─────────────────────────────────┐ │
│  │  1. Trim + ignorar vazias      │ │
│  │  2. Classificar a linha:       │ │
│  │                                │ │
│  │  ┌─────────┐  ┌──────────┐    │ │
│  │  │<tag>    │  │</tag>    │    │ │
│  │  │Abertura │  │Fechamento│    │ │
│  │  └────┬────┘  └────┬─────┘    │ │
│  │       │             │         │ │
│  │       ▼             ▼         │ │
│  │   push(tag)    tag == top?    │ │
│  │   na pilha     da pilha?     │ │
│  │                  │    │      │ │
│  │               ✅│    │❌    │ │
│  │                 ▼     ▼      │ │
│  │            pop(tag)  return  │ │
│  │                      null   │ │
│  │              ┌────────┐      │ │
│  │              │ Texto  │      │ │
│  │              │puro    │      │ │
│  │              └───┬────┘      │ │
│  │                  │           │ │
│  │                  ▼           │ │
│  │         depth > maxDepth?    │ │
│  │           ✅ │     │ ❌      │ │
│  │              ▼     ▼        │ │
│  │         Atualiza  Ignora    │ │
│  │         maxDepth            │ │
│  │         + salva             │ │
│  │         texto               │ │
│  └─────────────────────────────┘ │
│                                  │
│  Após processar todas as linhas: │
│  ┌──────────────────────┐        │
│  │ Pilha vazia           │        │
│  │ E texto encontrado?  │        │
│  │  ✅ → return texto   │        │
│  │  ❌ → return null    │        │
│  └──────────────────────┘        │
└──────────────────────────────────┘
```

### 📚 Funcionamento da Pilha (Stack)

```
Entrada HTML:          Estado da Pilha:          Profundidade:
─────────────          ─────────────────          ──────────────

<html>            →    [html]                     depth = 1
  <head>          →    [head, html]               depth = 2
    <title>       →    [title, head, html]        depth = 3
      Texto ★     →    [title, head, html]        depth = 3  ★ maxDepth!
    </title>      →    [head, html]               depth = 2
  </head>         →    [html]                     depth = 1
  <body>          →    [body, html]               depth = 2
    Texto         →    [body, html]               depth = 2  (3 > 2, ignora)
  </body>         →    [html]                     depth = 1
</html>           →    []                         depth = 0  ✅ Pilha vazia!

★ Resultado: texto no nível 3 é retornado
```

---

## 🏗️ Arquitetura do Código

### 📁 Estrutura de Arquivos

```
📦 glaucco_siqueira_de_lima/
├── 📄 HtmlAnalyzer.java      → Código principal (260 linhas)
├── 🧪 HtmlAnalyzerTest.java  → Testes unitários (248 linhas)
└── 📝 README.md               → Documentação (este arquivo)
```

### 🧩 Diagrama de Responsabilidades

```
┌─────────────────────────────────────────────────────────────┐
│                    HtmlAnalyzer.java                        │
│                                                             │
│  ┌─────────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │  🌐 Conexão     │  │  🔍 Parser   │  │  🏷️ Tags      │  │
│  │                 │  │              │  │               │  │
│  │ fetchHtmlContent│  │findDeepestTxt│  │ isOpeningTag  │  │
│  │                 │  │ processLine  │  │ isClosingTag  │  │
│  │ ► HTTP GET      │  │              │  │ parseOpening  │  │
│  │ ► Timeout 5s    │  │ ► Pilha      │  │ parseClosing  │  │
│  │ ► Status check  │  │ ► Profundida │  │               │  │
│  │ ► BufferedReader│  │ ► Malformado │  │ ► Regex valid │  │
│  └─────────────────┘  └──────────────┘  └───────────────┘  │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  📋 Constantes                                       │   │
│  │  URL_CONNECTION_ERROR │ MALFORMED_HTML               │   │
│  │  CONNECTION_TIMEOUT   │ READ_TIMEOUT                 │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔬 Raio-X dos Métodos

### 📌 Visão Geral

| Método              | Visibilidade | Responsabilidade                 | Retorno            |
| ------------------- | :----------: | -------------------------------- | ------------------ |
| `main`              |   `public`   | Orquestra o fluxo principal      | `void`             |
| `fetchHtmlContent`  |  `private`   | Faz download do HTML via HTTP    | `String` ou `null` |
| `findDeepestText`   |  `private`   | Encontra texto mais profundo     | `String` ou `null` |
| `processLine`       |  `private`   | Classifica e processa cada linha | `String` ou `null` |
| `processOpeningTag` |  `private`   | Empilha tag de abertura          | `""` ou `null`     |
| `processClosingTag` |  `private`   | Desempilha tag de fechamento     | `""` ou `null`     |
| `isOpeningTag`      |  `private`   | Verifica se é tag de abertura    | `boolean`          |
| `isClosingTag`      |  `private`   | Verifica se é tag de fechamento  | `boolean`          |
| `parseOpeningTag`   |  `private`   | Extrai nome de tag de abertura   | `String` ou `null` |
| `parseClosingTag`   |  `private`   | Extrai nome de tag de fechamento | `String` ou `null` |

### 🔎 Detalhamento

#### `main(String[] args)` — 🚀 Orquestrador

```
args[0] → URL → fetchHtmlContent() → findDeepestText() → println()
```

- Valida argumentos de entrada
- Coordena o fluxo entre conexão e parsing
- Trata os 3 cenários de saída

#### `fetchHtmlContent(String urlString)` — 📡 Conector HTTP

- Usa `java.net.URI` + `HttpURLConnection` (sem libs externas)
- Timeouts de **5 segundos** para conexão e leitura
- Verifica status HTTP (aceita apenas 2xx)
- Lê o body com `BufferedReader` + `StringBuilder`
- Usa `try-with-resources` para gerenciar o `Reader`
- Desconecta no `finally` para liberar recursos

#### `findDeepestText(String html)` — 🧠 Cérebro do Algoritmo

- **Estrutura de dados:** `Deque<String>` como pilha (LIFO)
- **Variáveis de controle:** `maxDepth` e `deepestText`
- Para cada linha: classifica → processa → compara profundidade
- **Validação final:** pilha deve estar vazia E texto deve existir

#### `processLine(String line, Deque<String> tagStack)` — 🔀 Classificador

```
É <tag>  ? → processOpeningTag()
É </tag> ? → processClosingTag()
Nenhum   ? → Retorna como texto puro
```

#### `isOpeningTag` / `isClosingTag` — 🏷️ Validadores

- Usa regex `[a-zA-Z][a-zA-Z0-9]*` para validar nomes de tags
- Rejeita tags com atributos (contendo espaços)
- Rejeita self-closing tags e tags vazias

---

## 🧪 Testes

O arquivo `HtmlAnalyzerTest.java` contém **13 testes** organizados em 4 categorias, usando **Reflection** para acessar métodos `private`.

### 📊 Cobertura de Testes

| Categoria           | Testes | Descrição                                                        |
| ------------------- | :----: | ---------------------------------------------------------------- |
| 🔍 **Profundidade** |   4    | Texto simples, múltiplos níveis, mesma profundidade, HTML vazio  |
| 🛡️ **Malformado**   |   4    | Tag não fechada, tags incompatíveis, tag extra, tag com atributo |
| 🏷️ **Tags**         |   4    | Validação de abertura/fechamento e extração de nomes             |
| 🌐 **Integração**   |   1    | Teste real com URL do desafio                                    |

### 🧪 Detalhamento dos Testes

```
📁 Testes de Profundidade
├── ✅ testDeepestTextSimple         → html>head>title = nível 3 ★
├── ✅ testDeepestTextMultipleLevels → a>b>c>d = nível 4 ★
├── ✅ testDeepestTextSameDepth      → Mesma prof. → retorna primeiro
└── ✅ testDeepestTextEmpty          → HTML vazio → null

📁 Testes de HTML Malformado (Bônus)
├── ✅ testMalformedUnclosedTag      → <div> sem </div> → null
├── ✅ testMalformedMismatchedTags   → <div> fechada com </span> → null
├── ✅ testMalformedExtraClosingTag  → </div> extra sem abertura → null
└── ✅ testMalformedTagWithAttributes→ <a href="..."> → null

📁 Testes de Tags
├── ✅ testIsOpeningTag              → <div>✅  </div>❌  <a href>❌
├── ✅ testIsClosingTag              → </div>✅  <div>❌  texto❌
├── ✅ testParseOpeningTag           → <div>→"div"  <>→null
└── ✅ testParseClosingTag           → </div>→"div"  </>→null

📁 Teste de Integração
└── ✅ testRealUrl                   → URL real do desafio Axur
```

### ▶️ Executar Testes

```bash
javac HtmlAnalyzer.java HtmlAnalyzerTest.java
java HtmlAnalyzerTest
```

---

## 🚀 Compilação e Execução

### 📋 Pré-requisitos

- ☕ **JDK 17** instalado e no `PATH`

### 🔨 Compilar

```bash
javac HtmlAnalyzer.java
```

### ▶️ Executar

```bash
java HtmlAnalyzer <URL>
```

### 📝 Exemplo

```bash
java HtmlAnalyzer http://hiring.axreng.com/internship/example1.html
```

**Saída esperada:**

```
This is the title.
```

---

## 📊 Tabela de Saídas

| Cenário                |       Saída no Console       | Quando Ocorre                                 |
| ---------------------- | :--------------------------: | --------------------------------------------- |
| ✅ **Sucesso**         | Texto do nível mais profundo | HTML válido com texto encontrado              |
| ⚠️ **HTML Malformado** |       `malformed HTML`       | Tags não fechadas, incompatíveis ou inválidas |
| ❌ **Erro de Conexão** |    `URL connection error`    | URL inválida, timeout ou erro HTTP            |

---

## 💡 Exemplo Prático

### Entrada

```bash
java HtmlAnalyzer http://hiring.axreng.com/internship/example1.html
```

### HTML obtido

```html
<html>
  <head>
    <title>This is the title. ← 📍 Nível 3 (html > head > title) ★</title>
  </head>
  <body>
    This is the body. ← 📍 Nível 2 (html > body)
  </body>
</html>
```

### Análise de profundidade

```
Nível 0 │
Nível 1 │── <html>
Nível 2 │   ├── <head>
Nível 3 │   │   └── <title>
        │   │       └── "This is the title." ⭐ MAIS PROFUNDO
Nível 2 │   └── <body>
        │       └── "This is the body."
```

### Saída

```
This is the title.
```

---

## 🛡️ Detecção de HTML Malformado (Bônus)

A solução implementa detecção completa de HTML malformado, identificando:

| Tipo de Erro          | Exemplo                             | Detecção                         |
| --------------------- | ----------------------------------- | -------------------------------- |
| 🔓 Tag não fechada    | `<div>` sem `</div>`                | Pilha não vazia ao final         |
| 🔄 Tags incompatíveis | `<div>` fechada com `</span>`       | Top da pilha ≠ tag de fechamento |
| ➕ Tag extra          | `</div>` sem `<div>` correspondente | Pilha vazia ao fechar            |
| 📎 Tag com atributo   | `<a href="link">`                   | Regex rejeita espaços no nome    |

### 🔍 Como funciona a validação

```
Abertura <tag>:
  ✅ Formato: <[a-zA-Z][a-zA-Z0-9]*>
  ❌ Rejeita: <>, <a href="x">, <br/>, < div>

Fechamento </tag>:
  ✅ Formato: </[a-zA-Z][a-zA-Z0-9]*>
  ✅ Tag DEVE ser igual ao topo da pilha
  ❌ Rejeita: </>, pilha vazia

Final do processamento:
  ✅ Pilha DEVE estar vazia (todas as tags fechadas)
  ✅ DEVE existir pelo menos um texto encontrado
```

---

## 📐 Decisões de Design

### ✅ Boas Práticas Aplicadas

| Prática                            | Implementação                                                           |
| ---------------------------------- | ----------------------------------------------------------------------- |
| 🎯 **Single Responsibility**       | Cada método tem uma única responsabilidade clara                        |
| 📛 **Constantes nomeadas**         | `URL_CONNECTION_ERROR`, `MALFORMED_HTML`, `CONNECTION_TIMEOUT`          |
| 📝 **Javadoc completo**            | Todos os métodos documentados com `@param` e `@return`                  |
| 🔒 **Encapsulamento**              | Apenas `main()` é público; todos os demais são `private static`         |
| 🛡️ **Tratamento de erros**         | `try-catch-finally`, validações de null, verificação de status HTTP     |
| 💾 **Gerenciamento de recursos**   | `try-with-resources` para `BufferedReader`, `disconnect()` no `finally` |
| 📊 **Estrutura de dados adequada** | `Deque<String>` (ArrayDeque) como pilha — mais eficiente que `Stack`    |
| 🧹 **Código limpo**                | Sem dependências externas, sem imports desnecessários                   |

### 🏛️ Por que `ArrayDeque` em vez de `Stack`?

> A classe `Stack` do Java é legada e baseada em `Vector` (sincronizada desnecessariamente).  
> `ArrayDeque` é a implementação recomendada pelo Javadoc para pilhas — mais rápida e moderna.

### 🔗 Por que `URI` em vez de `new URL()`?

> O construtor `new URL(String)` está **deprecated** desde o JDK 20.  
> Usar `new URI(String).toURL()` é a abordagem recomendada e compatível com JDK 17+.

---

## 📏 Conformidade com os Requisitos

### ✅ Requisitos Funcionais

- [x] Obtém HTML a partir de uma URL
- [x] Encontra o texto no nível mais profundo
- [x] Retorna o primeiro texto em caso de empate
- [x] Ignora espaços iniciais (indentação) e linhas em branco
- [x] 🎯 **Bônus:** Detecta HTML malformado → `"malformed HTML"`

### ✅ Requisitos Técnicos

- [x] Programa Java compilável com `javac HtmlAnalyzer.java`
- [x] Executável com `java HtmlAnalyzer <URL>`
- [x] JDK 17 — sem bibliotecas externas
- [x] Sem uso de pacotes HTML/XML/DOM
- [x] Apenas 3 tipos de output: texto, `"malformed HTML"`, `"URL connection error"`
- [x] Código fonte compatível com UTF-8

---

## 👤 Autor

**Glaucco Siqueira de Lima**

📧 Desenvolvido como parte do processo seletivo para **Software Development Intern** na **Axur**.
