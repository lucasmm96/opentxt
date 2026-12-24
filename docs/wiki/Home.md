[[Português|Home]] · [[English|en-Home]] · [[Español|es-Home]]

# Home

Bem-vindo à Wiki do OpenTxt.

## Sobre esta Wiki

Esta Wiki é a fonte única da verdade para a documentação técnica do OpenTxt.
Todo o conteúdo da Wiki é mantido em `docs/wiki/` no
[repositório principal](https://github.com/lucasmm96/opentxt) e é sincronizado
automaticamente para esta Wiki do GitHub sempre que há alterações em
`docs/wiki/**` na branch `main`, via
[GitHub Actions](https://github.com/lucasmm96/opentxt/blob/main/.github/workflows/wiki-sync.yml).

## Índice

| Seção | Página |
|---|---|
| Visão geral | [Visão geral](Overview) |
| Requisitos | [Requisitos e compatibilidade](Requisitos) |
| Instalação | [Instalação e primeiros passos](Instalacao) |
| Interface | [Interface e navegação](Interface) |
| Documentos | [Criação, abertura, edição e salvamento de documentos](Documentos) |
| Fluxos de arquivos | [Fluxos de criação e salvamento de arquivos](FluxosArquivos) |
| Codificações | [Codificações de texto e regras de identificação](Codificacoes) |
| Arquivos legados | [Arquivos com codificações legadas](CodificacoesLegadas) |
| Limites de tamanho | [Limites de tamanho de arquivo](LimitesTamanho) |
| Limitações de leitura/escrita | [Limitações de leitura e escrita](LimitesEscrita) |
| Erros | [Tratamento de erros e situações excepcionais](Erros) |
| Recentes | [Gerenciamento de documentos recentes](Recentes) |
| Configurações | [Preferências e configurações](Preferencias) |
| Permissões | [Permissões e acesso aos arquivos](Permissoes) |
| Armazenamento | [Armazenamento local e comportamento dos provedores de documentos](Armazenamento) |
| Internacionalização | [Internacionalização e idiomas disponíveis](Internacionalizacao) |
| Acessibilidade | [Acessibilidade](Acessibilidade) |
| Arquitetura | [Arquitetura e organização interna](Arquitetura) |
| Componentes | [Principais componentes e responsabilidades](Componentes) |
| Fluxos internos | [Fluxos internos relevantes](FluxosInternos) |
| Testes | [Testes automatizados](Testes) |
| Emulador | [Emulador Android para teste manual](Emulador) |
| Desenvolvimento | [Configuração do ambiente de desenvolvimento](Desenvolvimento) |
| Build | [Processo de build e geração de versões](Build) |
| Release | [Processo de release e publicação](Release) |
| Limitações conhecidas | [Limitações conhecidas](LimitesConhecidas) |
| Solução de problemas | [Solução de problemas comuns](SolucaoProblemas) |
| Site | [Site do projeto no GitHub Pages](Site) |

## Idiomas

Esta documentação existe em português, inglês e espanhol. Cada página tem o
seletor de idioma na primeira linha, e as páginas traduzidas levam um prefixo no
nome: `en-` para inglês, `es-` para espanhol. O índice de cada idioma está na
respectiva página inicial — [English](en-Home) · [Español](es-Home).

## Como ler esta Wiki

- Toda a documentação foi escrita a partir do comportamento real do código e dos
  testes — não há informações inventadas.
- Onde uma limitação ou não implementação existe, ela está registrada como tal,
  nunca como um recurso.
- Os arquivos são editados em `docs/wiki/` no repositório principal e
  sincronizados automaticamente com esta Wiki.

## Conclusão

O OpenTxt é um editor de texto para Android que funciona offline, sem
permissões, usando o Storage Access Framework — os documentos nunca são
copiados para dentro do app.
