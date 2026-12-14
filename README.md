# DevBox

Kit de ferramentas offline para o dia a dia de quem programa, feito em Kotlin com Jetpack Compose.

Sabe quando você precisa ver o que tem dentro de um JWT, formatar um JSON que veio de uma API ou converter um timestamp, e acaba colando dados sensíveis em sites aleatórios? O DevBox resolve isso no próprio celular, sem internet e sem enviar nada para lugar nenhum.

## Ferramentas

| Ferramenta | O que faz |
|---|---|
| **JWT Decoder** | Decodifica header e payload e mostra a data de expiração e se o token já expirou. Aceita o prefixo `Bearer`. |
| **JSON Formatter** | Formata, minifica e valida JSON, com mensagem de erro clara. |
| **Base64** | Codifica e decodifica texto, incluindo o modo URL-safe sem padding. |
| **Hash Generator** | MD5, SHA-1, SHA-256 e SHA-512 em tempo real. |
| **UUID Generator** | Gera 1, 5 ou 10 UUIDs v4 de uma vez. |
| **Timestamp** | Converte epoch (segundos ou milissegundos, detectados automaticamente) em data UTC e local, e data ISO 8601 em epoch. |

Todo resultado tem botão de copiar e texto selecionável.

## Stack

- Kotlin 2.1 e Jetpack Compose com Material 3 (cores dinâmicas no Android 12+)
- Navigation Compose
- kotlinx.serialization para o tratamento de JSON
- JUnit 4 nos testes unitários
- GitHub Actions: testes e build do APK a cada push

## Arquitetura

```
app/src/main/java/dev/samuelmacena/devbox/
├── core/          # Lógica pura em Kotlin, sem dependência do Android (testável na JVM)
├── ui/
│   ├── components/  # Componentes reutilizáveis (entrada, saída com copiar, erros)
│   ├── screens/     # Uma tela por ferramenta
│   └── theme/
└── MainActivity.kt  # Navegação entre as telas
```

A separação entre `core` e `ui` mantém as regras isoladas da interface: cada ferramenta é testada sem emulador.

## Como rodar

1. Abra o projeto no Android Studio (Ladybug ou mais recente).
2. Aguarde a sincronização do Gradle.
3. Rode no emulador ou em um aparelho com Android 8.0 ou superior.

Testes:

```bash
./gradlew testDebugUnitTest
```

## Como foi feito

Projeto desenvolvido com apoio de IA generativa (Claude), com especificação das funcionalidades, revisão do código e testes feitos por mim.

## Próximos passos

- Histórico local das últimas operações (Room)
- Testador de expressões regulares
- Verificação de assinatura HS256 no JWT
- Tema escuro forçado nas configurações
