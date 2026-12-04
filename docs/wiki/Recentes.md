# Gerenciamento de Documentos Recentes

## O que é

A lista de arquivos recentes armazena até **10** itens. Cada item é um
`RecentFile` com:

| Campo | Descrição |
|---|---|
| `uri` | Endereço do arquivo (string, do SAF) |
| `name` | Nome do arquivo (display name reportado pelo provedor) |
| `lastOpened` | Momento da última abertura ou escrita (epoch millis) |

A lista é persistida em **DataStore Preferences** como um array JSON.

## Comportamento

### Adição

Quando um documento é aberto ou salvo, o `recordRecent` é chamado:

- Move o item para a **frente** da lista.
- **Remove duplicatas** por URI.
- **Limita a 10 itens** (`MAX_ENTRIES`).

### Abertura do drawer

Quando o usuário abre o painel de recentes:

1. `pruneMissingRecents()` é chamado.
2. Para cada entrada, o app tenta `openInputStream(uri)`.
3. Se não conseguir ler (arquivo deletado ou permissão expirada), a entrada é
   removida via `removeAll()`.

> Isso ocorre no momento da abertura do drawer (não a cada mudança), pois
> toca o `ContentResolver` uma vez por entrada.

### Persistência de permissão

O app usa `PersistableDocumentContracts`, que adiciona
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION` aos contratos SAF. Isso permite
reabrir arquivos recentes mesmo após reiniciar o app ou o dispositivo.

> Se o provedor não suportar grants persistentes, o acesso morre com a
> Activity. O pruning remove entradas ilegíveis ao abrir o drawer.

## Limites

| Limite | Valor | Fonte |
|---|---|---|
| Máximo de itens | 10 | `RecentFilesRepository.MAX_ENTRIES` |
| Persistência | DataStore Preferences | `appDataStore` (nome "settings") |

## Exemplo de registro JSON (interno)

```json
[
  {
    "uri": "content://com.example.provider/root/document/123",
    "name": "minha-nota.txt",
    "lastOpened": 1733000000000
  }
]
```

> O JSON é um detalhe de implementação do DataStore Preferences; não é parte da
> interface pública.

## Remoção

O usuário pode remover qualquer item do drawer com o ícone ✕. O item é
removido do DataStore (`recentFilesRepository.remove`).

> **Nota sobre permissões**: remover um item da lista de recentes **não revoga**
> a permissão de acesso concedida pelo Android (Storage Access Framework). São
> duas coisas independentes: o registro que o app mantém e a autorização
> concedida pelo sistema. Veja [Permissões](Permissoes.md).