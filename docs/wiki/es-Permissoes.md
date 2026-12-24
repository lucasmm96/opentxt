[[Português|Permissoes]] · [[English|en-Permissoes]] · [[Español|es-Permissoes]]

# Permisos y Acceso a los Archivos

## Permisos declarados en el manifiesto

**Ningún permiso peligroso.** El manifiesto de la app declara:

```xml
<manifest ...>
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
</manifest>
```

- `INTERNET` y `ACCESS_NETWORK_STATE`: se usan **solo** para solicitar y mostrar
  los anuncios de Google AdMob. La edición de archivos no depende de la red.
- Sin `READ_EXTERNAL_STORAGE`
- Sin `WRITE_EXTERNAL_STORAGE`
- Sin `MANAGE_EXTERNAL_STORAGE`

El SDK de Google Mobile Ads combina automáticamente otros permisos no
peligrosos: `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`,
`ACCESS_ADSERVICES_TOPICS`, `WAKE_LOCK` y `FOREGROUND_SERVICE`.

## Cómo funciona el acceso

### Storage Access Framework (SAF)

1. El usuario elige un archivo con el **selector del sistema** (`ACTION_OPEN_DOCUMENT` /
   `ACTION_CREATE_DOCUMENT`).
2. Android concede a la app **permiso temporal** para ese `Uri` concreto.
3. La app usa `contentResolver.openInputStream(uri)` / `openOutputStream(uri)`.

El permiso es **por archivo**, no amplio.

### Permiso persistente (recientes)

Para que la lista de recientes funcione después de que la app se cierre o se
reinicie:

1. La app usa `PersistableDocumentContracts` (reimplementación de los contratos
   nativos) que añade `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`.
2. Al abrir o crear un archivo, la app llama a:
   ```kotlin
   contentResolver.takePersistableUriPermission(
       uri,
       Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
   )
   ```
3. Si el proveedor lo soporta, el permiso sobrevive a la muerte del proceso.

> Si el proveedor **no** soporta concesiones persistentes, el permiso muere con
> la Activity. La app ignora el error en silencio. Al intentar reabrir más tarde,
> `pruneMissingRecents` detecta que el archivo no es legible y elimina la entrada
> de la lista.

### Intents recibidos (`ACTION_VIEW` / `ACTION_EDIT`)

Cuando otra app envía un archivo vía "Abrir con" / "Editar con":

- `MainActivity` (`singleTask`) lo recibe vía `onNewIntent`.
- El `Uri` viene en `Intent.data` con MIME `text/*` (y algunos genéricos).
- La app lee el archivo usando la misma pipeline SAF.
- El permiso concedido es el del intent — normalmente **no persistente**.
- Si el usuario guarda, la app pide un permiso persistente si es un "Guardar
  como".

## Lo que la app NO puede hacer

- Explorar el almacenamiento (sin `QUERY_ALL_PACKAGES`, sin acceso directo al
  sistema de archivos).
- Acceder a archivos sin que el usuario los elija con el selector.
- Sincronizar o hacer copias de seguridad de archivos (sin cuenta y sin
  servidor propio; la red se usa solo para los anuncios).
- Revocar el permiso del sistema al eliminar de la lista de recientes.

> **Importante**: eliminar un archivo de la lista de recientes **borra solo el
> registro de la app** (URI, nombre, fecha). El **permiso de Android sigue
> vigente** hasta que se revoque manualmente en los ajustes del sistema o se
> desinstale la app.

## Tabla de permisos

| Tipo | Estado | Detalles |
|---|---|---|
| `READ_EXTERNAL_STORAGE` | No declarada | |
| `WRITE_EXTERNAL_STORAGE` | No declarada | |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Declaradas | Solo para solicitar y mostrar anuncios (Google AdMob) |
| `AD_ID`, `ACCESS_ADSERVICES_*`, `WAKE_LOCK`, `FOREGROUND_SERVICE` | Combinadas por el SDK de anuncios | No peligrosas |
| `MANAGE_EXTERNAL_STORAGE` | No declarada | |
| Concesiones SAF | Por archivo | Vía `ACTION_OPEN_DOCUMENT` / `ACTION_CREATE_DOCUMENT` |
| Concesiones persistentes | Best effort | `takePersistableUriPermission` si el proveedor lo soporta |
| Intents recibidos | Implícita | `Intent.data` con concesión temporal |
