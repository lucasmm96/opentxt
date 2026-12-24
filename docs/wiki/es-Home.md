[[Português|Home]] · [[English|en-Home]] · [[Español|es-Home]]

# Home

Bienvenido a la Wiki de OpenTxt.

## Sobre esta Wiki

Esta Wiki es la fuente única de la verdad para la documentación técnica de
OpenTxt. Todo el contenido de la Wiki se mantiene en `docs/wiki/` en el
[repositorio principal](https://github.com/lucasmm96/opentxt) y se sincroniza
automáticamente con esta Wiki de GitHub siempre que hay cambios en `docs/wiki/**`
en la rama `main`, mediante
[GitHub Actions](https://github.com/lucasmm96/opentxt/blob/main/.github/workflows/wiki-sync.yml).

## Índice

| Sección | Página |
|---|---|
| Visión general | [Visión general y objetivos](es-Overview) |
| Requisitos | [Requisitos y compatibilidad](es-Requisitos) |
| Instalación | [Instalación y primeros pasos](es-Instalacao) |
| Interfaz | [Interfaz y navegación](es-Interface) |
| Documentos | [Creación, apertura, edición y guardado de documentos](es-Documentos) |
| Flujos de archivos | [Flujos de creación y guardado de archivos](es-FluxosArquivos) |
| Codificaciones | [Codificaciones de texto y reglas de identificación](es-Codificacoes) |
| Archivos heredados | [Archivos con codificaciones heredadas](es-CodificacoesLegadas) |
| Límites de tamaño | [Límites de tamaño de archivo](es-LimitesTamanho) |
| Limitaciones de lectura/escritura | [Limitaciones de lectura y escritura](es-LimitesEscrita) |
| Errores | [Tratamiento de errores y situaciones excepcionales](es-Erros) |
| Recientes | [Gestión de documentos recientes](es-Recentes) |
| Ajustes | [Preferencias y ajustes](es-Preferencias) |
| Permisos | [Permisos y acceso a los archivos](es-Permissoes) |
| Almacenamiento | [Almacenamiento local y comportamiento de los proveedores de documentos](es-Armazenamento) |
| Internacionalización | [Internacionalización e idiomas disponibles](es-Internacionalizacao) |
| Accesibilidad | [Accesibilidad](es-Acessibilidade) |
| Arquitectura | [Arquitectura y organización interna](es-Arquitectura) |
| Componentes | [Principales componentes y responsabilidades](es-Componentes) |
| Flujos internos | [Flujos internos relevantes](es-FluxosInternos) |
| Pruebas | [Pruebas automatizadas](es-Testes) |
| Emulador | [Emulador Android para pruebas manuales](es-Emulador) |
| Desarrollo | [Configuración del entorno de desarrollo](es-Desarrollo) |
| Build | [Proceso de build y generación de versiones](es-Build) |
| Release | [Proceso de release y publicación](es-Release) |
| Limitaciones conocidas | [Limitaciones conocidas](es-LimitesConhecidas) |
| Solución de problemas | [Solución de problemas comunes](es-SolucaoProblemas) |
| Sitio | [Sitio del proyecto en GitHub Pages](es-Site) |

## Idiomas

Esta documentación existe en portugués, inglés y español. Cada página tiene el
selector de idioma en la primera línea, y las páginas traducidas llevan un
prefijo en el nombre: `en-` para inglés, `es-` para español. El índice de cada
idioma está en su respectiva página inicial — [English](en-Home) · [Español](es-Home).

## Cómo leer esta Wiki

- Toda la documentación se escribió a partir del comportamiento real del código y
  de las pruebas — no hay información inventada.
- Donde existe una limitación o algo no implementado, queda registrado como tal,
  nunca como una función.
- Los archivos se editan en `docs/wiki/` en el repositorio principal y se
  sincronizan automáticamente con esta Wiki.

## Conclusión

OpenTxt es un editor de texto para Android que funciona sin conexión, sin
permisos, usando el Storage Access Framework — los documentos nunca se copian
dentro de la app.
