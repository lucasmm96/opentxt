[[Português|Home]] · [[English|en-Home]] · [[Español|es-Home]]

# Home

Welcome to the OpenTxt Wiki.

## About this Wiki

This Wiki is the single source of truth for OpenTxt's technical documentation.
All the Wiki content is kept in `docs/wiki/` in the
[main repository](https://github.com/lucasmm96/opentxt) and is synced
automatically to this GitHub Wiki whenever there are changes in `docs/wiki/**`
on the `main` branch, via
[GitHub Actions](https://github.com/lucasmm96/opentxt/blob/main/.github/workflows/wiki-sync.yml).

## Index

| Section | Page |
|---|---|
| Overview | [Overview and goals](en-Overview) |
| Requirements | [Requirements and compatibility](en-Requisitos) |
| Installation | [Installation and first steps](en-Instalacao) |
| Interface | [Interface and navigation](en-Interface) |
| Documents | [Creating, opening, editing and saving documents](en-Documentos) |
| File flows | [File creation and saving flows](en-FluxosArquivos) |
| Encodings | [Text encodings and detection rules](en-Codificacoes) |
| Legacy files | [Files with legacy encodings](en-CodificacoesLegadas) |
| Size limits | [File size limits](en-LimitesTamanho) |
| Read/write limitations | [Read and write limitations](en-LimitesEscrita) |
| Errors | [Error handling and exceptional situations](en-Erros) |
| Recents | [Managing recent documents](en-Recentes) |
| Settings | [Preferences and settings](en-Preferencias) |
| Permissions | [Permissions and file access](en-Permissoes) |
| Storage | [Local storage and document provider behaviour](en-Armazenamento) |
| Internationalisation | [Internationalisation and available languages](en-Internacionalizacao) |
| Accessibility | [Accessibility](en-Acessibilidade) |
| Architecture | [Architecture and internal organisation](en-Arquitetura) |
| Components | [Main components and responsibilities](en-Componentes) |
| Internal flows | [Relevant internal flows](en-FluxosInternos) |
| Tests | [Automated tests](en-Testes) |
| Emulator | [Android emulator for manual testing](en-Emulador) |
| Development | [Development environment setup](en-Desenvolvimento) |
| Build | [Build process and version generation](en-Build) |
| Release | [Release and publishing process](en-Release) |
| Known limitations | [Known limitations](en-LimitesConhecidas) |
| Troubleshooting | [Troubleshooting common problems](en-SolucaoProblemas) |
| Site | [Project site on GitHub Pages](en-Site) |

## Languages

This documentation exists in Portuguese, English and Spanish. Every page has the
language switcher on its first line, and the translated pages carry a prefix in
the file name: `en-` for English, `es-` for Spanish. Each language's index is on
its own home page — [English](en-Home) · [Español](es-Home).

## How to read this Wiki

- All the documentation was written from the real behaviour of the code and the
  tests — there is no invented information.
- Where a limitation or an unimplemented feature exists, it is recorded as such,
  never as a feature.
- The files are edited in `docs/wiki/` in the main repository and synced
  automatically to this Wiki.

## Conclusion

OpenTxt is a text editor for Android that works offline, without permissions,
using the Storage Access Framework — documents are never copied into the app.
