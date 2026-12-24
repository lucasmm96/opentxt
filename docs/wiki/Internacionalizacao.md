[[Português|Internacionalizacao]] · [[English|en-Internacionalizacao]] · [[Español|es-Internacionalizacao]]

# Internacionalização e Idiomas Disponíveis

## Base e overrides

O app usa strings em três localidades:

| Local | Conteúdo |
|---|---|
| `res/values/` | **Inglês** (padrão/base) |
| `res/values-pt/` | **Português brasileiro** (override) |
| `res/values-es/` | **Espanhol** (override) |

> As strings em `res/values/` são a base. `values-pt` e `values-es` substituem
> as strings que têm tradução. As strings não traduzidas ficam com o valor da
> base (English).

Cada pasta de localidade contém quatro arquivos traduzíveis, e os quatro andam
juntos:

| Arquivo | Conteúdo |
|---|---|
| `strings.xml` | Interface (telas, botões, diálogos, mensagens, plurais) |
| `tutorial.xml` | Texto do tutorial de primeiro uso |
| `privacy.xml` | Política de privacidade lida dentro do app |
| `changelog.xml` | Notas de versão (um `string-array` por versão) |

> `res/values/` tem ainda `colors.xml` e `themes.xml`, que não são traduzíveis.

## Escolha do idioma dentro do app

O idioma da interface é escolhido **dentro do app** e é **independente do idioma
do aparelho**. Quem define isso é o enum `AppLanguage`
(`model/AppLanguage.kt`):

| Opção | `storageValue` | `languageTag` | Pasta de recursos |
|---|---|---|---|
| Seguir o sistema | `system` | (nenhum) | a do aparelho |
| Português (Brasil) | `pt-BR` | `pt-BR` | `values-pt` |
| Español | `es` | `es` | `values-es` |
| English | `en` | `en` | `values` (base) |

- `SYSTEM` não carrega tag: significa "o que o aparelho estiver usando".
- Um `storageValue` desconhecido cai para `SYSTEM`
  (`AppLanguage.fromStorage`), então renomear um valor sem migração devolve o app
  ao comportamento de sistema em vez de quebrar.
- Os nomes dos idiomas ficam sempre escritos no próprio idioma, em todos os
  locales: quem escolheu o errado ainda precisa reconhecer o caminho de volta.

### Onde a escolha é guardada

Em `SharedPreferences` (`data/LanguageRepository.kt`, arquivo `language`, chave
`app_language`) — e **não** no DataStore compartilhado. O motivo é o momento da
leitura: a escolha precisa ser lida de forma **síncrona** em
`attachBaseContext`, antes de os recursos da Activity existirem e antes de
qualquer `Flow` do DataStore poder emitir. Veja
[Preferências](Preferencias) para a regra completa de armazenamento.

### Como a escolha é aplicada

`MainActivity.attachBaseContext` (`MainActivity.kt`) roda antes de `setContent`,
e é ali que o locale entra:

1. Lê a escolha com `LanguageRepository(newBase).current()`.
2. Converte `languageTag` em `Locale` (`Locale.forLanguageTag`). Para `SYSTEM`,
   usa `Resources.getSystem().configuration.locales[0]` — os recursos crus da
   plataforma, que continuam reportando o locale do aparelho mesmo depois de uma
   execução anterior ter mudado o default do processo.
3. Chama `Locale.setDefault(locale)`, para que datas relativas e qualquer outra
   formatação de locale padrão sigam o idioma do app, e não o do aparelho.
4. Monta um `Configuration` com `setLocale` e o entrega via
   `createConfigurationContext`.

> Isso não pode ser feito no Compose: quando `setContent` roda, os recursos da
> Activity já foram construídos, e **toda** string do app — inclusive a política
> de privacidade e as notas de versão — resolve contra eles. Por isso o idioma
> não depende do locale do dispositivo nem de nenhuma configuração de sistema.

### Por que trocar o idioma recria a Activity

`SettingsScreen` chama `viewModel.setAppLanguage(...)` e, em seguida,
`Activity.recreate()`. Como o locale é aplicado em `attachBaseContext`, a
recriação é o único caminho que faz o novo idioma aparecer: a Activity é
reconstruída, `attachBaseContext` roda de novo e agora lê o valor recém-gravado.

> A gravação usa `apply()`, que atualiza o mapa em memória na hora, então a
> releitura durante a recriação sempre enxerga o valor novo.

## Plurals

Os plurais usam a sintaxe Android `<plurals>` com atributos `quantity`.
**Português e Espanhol exigem a quantidade `many`** ao lado de `one`/`other`, e
os quatro plurais do app já a têm nos dois locales:

| Plural | Onde aparece |
|---|---|
| `search_matches` | Contador de ocorrências da busca |
| `status_words` | Contador de palavras na barra de status |
| `status_chars` | Contador de caracteres na barra de status |
| `status_lines` | Contador de linhas na barra de status |

> A ferramenta `lint` avisa quando um locale traduzido omite `many`. O inglês
> (base) usa apenas `one`/`other`, que é o correto para a língua.

## Acesso às strings no Compose

- O Compose usa `LocalResources.current` para acessar strings — só ele invalida
  em mudança de configuração, porque é recomposto quando o locale muda.
- `LocalContext.getString()` **não invalida** em mudança de configuração (usa o
  contexto da Activity atual), e o lint falha o build (`abortOnError = true`) se
  for usado dentro de composables.

> Exemplo no código: `EditorScreen` guarda `val resources = LocalResources.current`
> e monta as mensagens a partir dele, justamente para que uma troca de idioma se
> reflita nas mensagens.

## Convenção de nomenclatura

- As chaves de string são **iguais nos três arquivos** — os três `strings.xml`
  têm exatamente o mesmo conjunto de recursos, e o mesmo vale para `tutorial.xml`,
  `privacy.xml` e `changelog.xml`.
- Apenas o valor textual muda. Alguns valores são deliberadamente iguais nos três
  locales: o nome do app e os nomes dos próprios idiomas.
- Novas strings devem ser adicionadas aos três locales simultaneamente — e, nos
  casos de tutorial, privacidade e notas de versão, ao arquivo correspondente nos
  três locales, não só ao `strings.xml`.
