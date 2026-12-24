[[Português|Permissoes]] · [[English|en-Permissoes]] · [[Español|es-Permissoes]]

# Permissões e Acesso aos Arquivos

## Permissões declaradas no manifesto

**Nenhuma permissão perigosa.** O manifesto do app declara:

```xml
<manifest ...>
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
</manifest>
```

- `INTERNET` e `ACCESS_NETWORK_STATE`: usadas **apenas** para pedir e exibir os
  anúncios do Google AdMob. A edição de arquivos não depende da rede.
- Sem `READ_EXTERNAL_STORAGE`
- Sem `WRITE_EXTERNAL_STORAGE`
- Sem `MANAGE_EXTERNAL_STORAGE`

O SDK do Google Mobile Ads mescla automaticamente outras permissões não
perigosas: `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`,
`ACCESS_ADSERVICES_TOPICS`, `WAKE_LOCK` e `FOREGROUND_SERVICE`.

## Como o acesso funciona

### Storage Access Framework (SAF)

1. O usuário escolhe um arquivo via **seletor do sistema** (`ACTION_OPEN_DOCUMENT` /
   `ACTION_CREATE_DOCUMENT`).
2. O Android concede ao app **permissão temporária** para aquele `Uri` específico.
3. O app usa `contentResolver.openInputStream(uri)` / `openOutputStream(uri)`.

A permissão é **por arquivo**, não ampla.

### Permissão persistente (recents)

Para a lista de recentes funcionar após o app ser fechado/reiniciado:

1. O app usa `PersistableDocumentContracts` (reimplementação dos contratos
   nativos) que adiciona `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`.
2. Ao abrir/criar um arquivo, o app chama:
   ```kotlin
   contentResolver.takePersistableUriPermission(
       uri,
       Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
   )
   ```
3. Se o provedor suportar, a permissão sobrevive à morte do processo.

> Se o provedor **não** suportar grants persistentes, a permissão morre com a
> Activity. O app ignora o erro silenciosamente. Ao tentar reabrir mais tarde,
> o `pruneMissingRecents` detecta que o arquivo não é legível e remove a
> entrada da lista.

### Intenções recebidas (`ACTION_VIEW` / `ACTION_EDIT`)

Quando outro app envia um arquivo via "Abrir com" / "Editar com":

- O `MainActivity` (`singleTask`) recebe via `onNewIntent`.
- O `Uri` vem no `Intent.data` com MIME `text/*` (e alguns genéricos).
- O app lê o arquivo usando a mesma pipeline SAF.
- A permissão concedida é a do intent — tipicamente **não persistente**.
- Se o usuário salvar, o app pede permissão persistente se for "Save as".

## O que o app NÃO pode fazer

- Varrer o armazenamento (sem `QUERY_ALL_PACKAGES`, sem acesso direto ao
  sistema de arquivos).
- Acessar arquivos sem o usuário escolher via seletor.
- Sincronizar ou fazer backup de arquivos (sem conta e sem servidor próprio;
  a rede é usada apenas para os anúncios).
- Revogar a permissão do sistema ao remover da lista de recentes.

> **Importante**: remover um arquivo da lista de recentes **apaga apenas o
> registro do app** (URI, nome, data). A **permissão do Android permanece
> válida** até ser revogada manualmente nas configurações do sistema ou ao
> desinstalar o app.

## Tabela de permissões

| Tipo | Status | Detalhes |
|---|---|---|
| `READ_EXTERNAL_STORAGE` | Não declarada | |
| `WRITE_EXTERNAL_STORAGE` | Não declarada | |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Declaradas | Apenas para pedir e exibir anúncios (Google AdMob) |
| `AD_ID`, `ACCESS_ADSERVICES_*`, `WAKE_LOCK`, `FOREGROUND_SERVICE` | Mescladas pelo SDK de anúncios | Não perigosas |
| `MANAGE_EXTERNAL_STORAGE` | Não declarada | |
| SAF grants | Por arquivo | Via `ACTION_OPEN_DOCUMENT` / `ACTION_CREATE_DOCUMENT` |
| Persistable grants | Best effort | `takePersistableUriPermission` se provedor suportar |
| Intenções recebidas | Implícita | `Intent.data` com grant temporário |