[[Português|Recentes]] · [[English|en-Recentes]] · [[Español|es-Recentes]]

# Gestión de Documentos Recientes

## Qué es

La lista de archivos recientes almacena hasta **10** elementos. Cada elemento es
un `RecentFile` con:

| Campo | Descripción |
|---|---|
| `uri` | Dirección del archivo (string, del SAF) |
| `name` | Nombre del archivo (display name informado por el proveedor) |
| `lastOpened` | Momento de la última apertura o de la grabación como archivo nuevo (epoch millis) |

La lista se persiste en **DataStore Preferences** como un array JSON.

> Cuando el proveedor no informa un display name, la fila muestra el final del
> URI — y, si ni eso existe, el URI completo
> (`RecentFileRow.displayName()`).

## Dónde aparece la lista

| Lugar | Cómo |
|---|---|
| Pantalla inicial (`ui/start/StartScreen.kt`) | Lista integrada, debajo de "Nuevo documento" y "Abrir archivo" |
| Cajón del editor (`ui/RecentFilesDrawer.kt`) | Se abre con el elemento "Archivos recientes" del menú del editor |

Los dos muestran la misma lista y la misma fila (`ui/RecentFileRow.kt`), y en los
dos se pueden abrir y eliminar elementos. El cajón tiene un **botón de atrás**
(`action_back`) arriba, que lo cierra; la pantalla inicial no tiene cajón ni botón
de atrás, porque la lista ya está en la propia pantalla.

> Cuando la lista está vacía, los dos lugares muestran `recents_empty` en lugar de
> las filas.

## Comportamiento

### Adición

Cuando un documento se **abre**, o cuando se graba un archivo nuevo (Save As), se
llama a `recordRecent`:

- Mueve el elemento al **frente** de la lista.
- **Elimina duplicados** por URI.
- **Limita a 10 elementos** (`MAX_ENTRIES`).

> Guardar un documento que ya está en la lista **no** lo reinserta ni lo
> reordena: solo un archivo nuevo entra en recientes.

### Apertura del cajón

Antes de mostrar la lista, se llama a `pruneMissingRecents()`:

1. Para cada entrada, la app intenta `openInputStream(uri)`.
2. Si no consigue leer (archivo eliminado o permiso caducado), la entrada se
   elimina vía `removeAll()`.

> Esto ocurre cuando el cajón se abre y cuando se compone la pantalla inicial — no
> en cada cambio —, porque toca el `ContentResolver` una vez por entrada.

### Persistencia del permiso

La app usa `PersistableDocumentContracts`, que añade
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION` a los contratos SAF. Eso permite reabrir
archivos recientes incluso después de reiniciar la app o el dispositivo.

> Si el proveedor no soporta concesiones persistentes, el acceso muere con la
> Activity. El pruning elimina las entradas ilegibles al abrir el cajón.

## Límites

| Límite | Valor | Fuente |
|---|---|---|
| Máximo de elementos | 10 | `RecentFilesRepository.MAX_ENTRIES` |
| Persistencia | DataStore Preferences | `appDataStore` (nombre "settings") |

## Ejemplo de registro JSON (interno)

```json
[
  {
    "uri": "content://com.example.provider/root/document/123",
    "name": "minha-nota.txt",
    "lastOpened": 1733000000000
  }
]
```

> El JSON es un detalle de implementación de DataStore Preferences; no forma parte
> de la interfaz pública.

## Eliminación

El usuario puede eliminar cualquier elemento con el icono ✕, tanto en el cajón
del editor como en la lista de la pantalla inicial. El elemento se elimina del
DataStore (`recentFilesRepository.remove`).

> **Nota sobre permisos**: eliminar un elemento de la lista de recientes **no
> revoca** el permiso de acceso concedido por Android (Storage Access Framework).
> Son dos cosas independientes: el registro que mantiene la app y la autorización
> concedida por el sistema. Ver [Permisos](es-Permissoes).
