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

## Plurals

Os plurais usam a sintaxe Android `<plurals>` com atributos `quantity`.
Atenção: **Português e Espanhol exigem a quantidade `many`** ao lado de `one`/`other`.

> A ferramenta `lint` avisa quando um locale traduzido omite `many`. Os plurais
> atuais em português e espanhol têm `one` e `other`, mas **estão faltando
> `many`** em alguns locais — isso pode ser sinalizado pelo lint. Isso é um
> comportamento atual do app, documentado aqui como observação.

## Como as traduções funcionam

- O Compose usa `LocalResources.current` para acessar strings — isso invalida
  em mudança de configuração (idioma, tema).
- `LocalContext.getString()` **não invalida** em mudança de idioma (usa o
  contexto da Activity atual) e o lint falha (`abortOnError = true`) se usado
  dentro de composables. O código segue a regra de preferir `LocalResources.current`.

## Idiomas suportados pelo app

| Idioma | Código | Arquivo |
|---|---|---|
| Português (Brasil) | pt-BR | `res/values-pt/strings.xml` |
| Inglês (EUA) | en-US | `res/values/` (base) |
| Espanhol (ES) | es-ES | `res/values-es/strings.xml` |

## Strings traduzidas principais

As strings que têm versão em português e espanhol:

| String | pt-BR | en-US | es-ES |
|---|---|---|---|
| TopAppBar actions | Sim | Base | Sim |
| Theme picker | Sim | Base | Sim |
| Recents drawer | Sim | Base | Sim |
| Search/replace UI | Sim | Base | Sim |
| Editor placeholder | Sim | Base | Sim |
| Status counters | Sim | Base | Sim |
| Unsaved changes dialog | Sim | Base | Sim |
| Error messages | Sim | Base | Sim |
| Feedback/feedback | Sim | Base | Sim |

> Todas as demais strings (IDs de recurso que não têm versão em pt/es) caem
> de volta para a versão em inglês (`res/values/`).

## Convenção de nomenclatura

- Chaves de string são **iguais em todos os três arquivos** (mesmo nome de recurso).
- Apenas o valor textual muda.
- Novas strings devem ser adicionadas aos três arquivos simultaneamente.