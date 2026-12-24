[[Português|Preferencias]] · [[English|en-Preferencias]] · [[Español|es-Preferencias]]

# Preferências e Configurações

## Armazenamento: DataStore Preferences

O OpenTxt usa o **DataStore Preferences** (não banco de dados). Há exatamente
**um** DataStore para todo o processo:

```
Context.appDataStore → preferencesDataStore(name = "settings")
```

Todo repositório deve usar `Context.appDataStore` em vez de declarar seu
próprio `preferencesDataStore`. Criar um segundo delegate para o mesmo nome de
arquivo lança exceção em tempo de execução.

### A exceção deliberada: o idioma

O idioma da interface **não** fica no DataStore. É a única preferência gravada
em `SharedPreferences` (`data/LanguageRepository.kt`, arquivo `language`, chave
`app_language`), e isso é intencional:

- A escolha precisa ser lida de forma **síncrona** em
  `MainActivity.attachBaseContext`, antes de os recursos da Activity existirem.
- Um `Flow` do DataStore só emite depois de um ciclo assíncrono de I/O; não há
  como obter o valor dali nesse ponto do ciclo de vida. Lê-lo ali significaria
  bloquear a thread principal em acesso a disco durante a inicialização a frio.

A regra do "um único DataStore" continua valendo para tudo o que é assíncrono. O
idioma é a exceção, e é a única.

> A gravação usa `SharedPreferences.edit { }` (`apply()`), que atualiza o mapa
> em memória imediatamente. Por isso a releitura disparada por `recreate()`
> sempre enxerga o valor novo, mesmo dentro do mesmo processo.

## O que é guardado

| Chave | Tipo | Descrição | Local |
|---|---|---|---|
| `theme_mode` | String | Preferência de tema (light / dark / system) | DataStore |
| `recent_files` | String (JSON) | Lista de até 10 arquivos recentes | DataStore |
| `has_seen_tutorial` | Boolean | Se o tutorial de primeiro uso já foi exibido | DataStore |
| `app_language` | String | Idioma da interface (`system` / `pt-BR` / `es` / `en`) | SharedPreferences |

> `editor_*` (texto, URI, nome, dirty flag, encoding) são gravadas no
> `SavedStateHandle` (survive process death), não no DataStore Preferences.
> Documentos acima de 100.000 caracteres são deliberadamente excluídos do
> `SavedStateHandle` (limite do `Bundle` ~1 MB).

## Tema

- Opções: **Claro**, **Escuro**, **Seguir o sistema**.
- Persistido em DataStore como `theme_mode`.
- Restaurado na inicialização do ViewModel (`themeRepository.themeMode.first()`).
- O estado do tema vive em `EditorState.themeMode`.
- Dois pontos de acesso, ambos chamando `viewModel.setThemeMode(mode)`: a tela de
  configurações (`ui/settings/SettingsScreen.kt`) e o menu do editor
  (`ui/EditorScreen.kt`).
- A aplicação acontece acima das telas, em `MainActivity`, para que a janela
  inteira — inclusive os ícones da barra do sistema — troque junto.

## Idioma

- Opções: **Seguir o sistema**, **Português (Brasil)**, **Español**, **English**.
- Definido pelo enum `AppLanguage` (`model/AppLanguage.kt`): `storageValue` é o
  que vai para o disco, `languageTag` é o que vira locale.
- Persistido em `SharedPreferences` como `app_language`.
- Restaurado de forma síncrona na inicialização do ViewModel.
- O estado vive em `EditorState.appLanguage`.
- Escolher um idioma chama `viewModel.setAppLanguage(...)` e, em seguida,
  `Activity.recreate()`. O locale só é aplicado em `attachBaseContext`, então a
  recriação é o que torna a escolha visível.
- Os nomes dos idiomas ficam sempre escritos no próprio idioma, para que quem
  escolheu o errado consiga reconhecer o caminho de volta.

> Como o locale é aplicado e como as três pastas de recursos são escolhidas está
> em [Internacionalização](Internacionalizacao).

## A tela de configurações

`ui/settings/SettingsScreen.kt` reúne, nesta ordem:

| Seção | Conteúdo |
|---|---|
| Tema | Claro / Escuro / Seguir o sistema |
| Idioma | Seguir o sistema / Português (Brasil) / Español / English |
| (sem título) | Como usar (tutorial), Política de privacidade, Novidades (changelog) |
| Sobre | Nome do app, versão instalada e contato |

> A versão exibida é lida do `PackageManager`, não de uma constante: é a versão
> realmente instalada no aparelho.

## Primeiro uso

- `has_seen_tutorial` (DataStore) controla se o tutorial já foi mostrado.
- `OpentxtApp` empurra `Screen.Tutorial` sobre a tela inicial quando o valor é
  `false`. A checagem exige que a pilha esteja **apenas** na tela inicial, então
  um arquivo aberto por outro app não é interrompido pelo tutorial.
- `markTutorialSeen()` grava `true` de forma idempotente.
- O tutorial pode ser revisto a qualquer momento por "Como usar" nas
  configurações, mesmo depois de marcado como visto.

## Formato JSON dos recentes

Array JSON de objetos `RecentFile`:

```json
[
  {"uri":"content://...","name":"nota.txt","lastOpened":1733000000000}
]
```

A leitura é tolerante: um JSON truncado ou mal formado produz qualquer
entrada legível em vez de travar o app.

## Não-há configurações para

- Limite de tamanho de arquivo (fixo em 5 MiB)
- Limite de recentes (fixo em 10)
- Codificação padrão (autodetectada)
- Localização do cache de documentos (não existe)
- Configurações de backup (backup desativado no manifesto)

## Corrupção

Se o arquivo de preferências estiver corrompido, o DataStore lança `IOException`
que é capturado e cai para o padrão vazio. O próximo write repara.

> O idioma não passa por esse caminho, porque não está no DataStore: um valor
> desconhecido em `app_language` cai para `SYSTEM` em `AppLanguage.fromStorage`,
> e o app volta a seguir o aparelho em vez de falhar.
