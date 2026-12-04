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

## O que é guardado

| Chave | Tipo | Descrição | Local |
|---|---|---|---|
| `theme_mode` | String | Preferência de tema (light / dark / system) | DataStore |
| `recent_files` | String (JSON) | Lista de até 10 arquivos recentes | DataStore |

> `editor_*` (texto, URI, nome, dirty flag, encoding) são gravadas no
> `SavedStateHandle` (survive process death), não no DataStore Preferences.
> Documentos acima de 100.000 caracteres são deliberadamente excluídos do
> `SavedStateHandle` (limite do `Bundle` ~1 MB).

> `editor_*` são gravadas no `SavedStateHandle` (survive process death), não no
> DataStore Preferences. Documentos acima de 100.000 caracteres são
> deliberadamente excluídos do `SavedStateHandle` (limite do `Bundle` ~1 MB).

## Tema

- Opções: **Claro**, **Escuro**, **Seguir o sistema**.
- Persistido em DataStore como `theme_mode`.
- Restaurado na inicialização do ViewModel.
- O estado do tema vive em `EditorState.themeMode`.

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