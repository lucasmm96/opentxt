[[Português|Recentes]] · [[English|en-Recentes]] · [[Español|es-Recentes]]

# Gerenciamento de Documentos Recentes

## O que é

A lista de arquivos recentes armazena até **10** itens. Cada item é um
`RecentFile` com:

| Campo | Descrição |
|---|---|
| `uri` | Endereço do arquivo (string, do SAF) |
| `name` | Nome do arquivo (display name reportado pelo provedor) |
| `lastOpened` | Momento da última abertura ou gravação como novo arquivo (epoch millis) |

A lista é persistida em **DataStore Preferences** como um array JSON.

> Quando o provedor não reporta um display name, a linha mostra o final da URI —
> e, se nem isso existir, a URI inteira (`RecentFileRow.displayName()`).

## Onde a lista aparece

| Lugar | Como |
|---|---|
| Tela inicial (`ui/start/StartScreen.kt`) | Lista embutida, abaixo de "Novo documento" e "Abrir arquivo" |
| Gaveta do editor (`ui/RecentFilesDrawer.kt`) | Aberta pelo item "Arquivos recentes" no menu do editor |

As duas mostram a mesma lista e a mesma linha (`ui/RecentFileRow.kt`), e nas duas
dá para abrir e remover itens. A gaveta tem um **botão de voltar**
(`action_back`) no topo, que a fecha; a tela inicial não tem gaveta nem botão de
voltar, porque a lista já está na própria tela.

> Quando a lista está vazia, os dois lugares mostram `recents_empty` no lugar das
> linhas.

## Comportamento

### Adição

Quando um documento é **aberto**, ou quando um arquivo novo é gravado (Save As),
o `recordRecent` é chamado:

- Move o item para a **frente** da lista.
- **Remove duplicatas** por URI.
- **Limita a 10 itens** (`MAX_ENTRIES`).

> Salvar um documento que já está na lista **não** o reinsere nem o reordena: só
> um arquivo novo entra nos recentes.

### Abertura do drawer

Antes de mostrar a lista, `pruneMissingRecents()` é chamado:

1. Para cada entrada, o app tenta `openInputStream(uri)`.
2. Se não conseguir ler (arquivo deletado ou permissão expirada), a entrada é
   removida via `removeAll()`.

> Isso ocorre quando a gaveta abre e quando a tela inicial é composta — não a
> cada mudança —, pois toca o `ContentResolver` uma vez por entrada.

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

O usuário pode remover qualquer item com o ícone ✕, tanto na gaveta do editor
quanto na lista da tela inicial. O item é removido do DataStore
(`recentFilesRepository.remove`).

> **Nota sobre permissões**: remover um item da lista de recentes **não revoga**
> a permissão de acesso concedida pelo Android (Storage Access Framework). São
> duas coisas independentes: o registro que o app mantém e a autorização
> concedida pelo sistema. Veja [Permissões](Permissoes).
