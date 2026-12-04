# Home

Bem-vindo à Wiki do OpenTxt.

## Sobre esta Wiki

Esta Wiki é a fonte única da verdade para a documentação técnica do OpenTxt.
Todo o conteúdo da Wiki fica em [`docs/wiki/`](../../README.md) no repositório,
e é sincronizada automaticamente no [GitHub Wiki](https://github.com/lucasmm96/opentxt/wiki) quando houver
alterações em `docs/wiki/**` (ver [Workflow de sincronização](../../.github/workflows/wiki-sync.yml)).

## Índice

| Seção | Página |
|---|---|
| Visão geral | [Home/Overview](Overview.md) |
| Requisitos | [Requisitos e compatibilidade](Requisitos.md) |
| Instalação | [Instalação e primeiros passos](Instalacao.md) |
| Interface | [Interface e navegação](Interface.md) |
| Documentos | [Crição, abertura, edição e salvamento de documentos](Documentos.md) |
| Fluxos de arquivos | [Fluxos de criação e salvamento de arquivos](FluxosArquivos.md) |
| Codificações | [Codificações de texto e regras de identificação](Codificacoes.md) |
| Arquivos legados | [Arquivos com codificações legadas](CodificacoesLegadas.md) |
| Limites de tamanho | [Limites de tamanho de arquivo](LimitesTamanho.md) |
| Limitações de leitura/escrita | [Limitações de leitura e escrita](LimitesEscrita.md) |
| Erros | [Tratamento de erros e situações excepcionais](Erros.md) |
| Recentes | [Gerenciamento de documentos recentes](Recentes.md) |
| Configurações | [Preferências e configurações](Preferencias.md) |
| Permissões | [Permissões e acesso aos arquivos](Permissoes.md) |
| Armazenamento | [Armazenamento local e comportamento dos provedores de documentos](Armazenamento.md) |
| Internacionalização | [Internacionalização e idiomas disponíveis](Internacionalizacao.md) |
| Acessibilidade | [Acessibilidade](Acessibilidade.md) |
| Arquitetura | [Arquitetura e organização interna](Arquitetura.md) |
| Componentes | [Principais componentes e responsabilidades](Componentes.md) |
| Fluxos internos | [Fluxos internos relevantes](FluxosInternos.md) |
| Testes | [Testes automatizados](Testes.md) |
| Desenvolvimento | [Configuração do ambiente de desenvolvimento](Desenvolvimento.md) |
| Build | [Processo de build e geração de versões](Build.md) |
| Release | [Processo de release e publicação](Release.md) |
| Limitações conhecidas | [Limitações conhecidas](LimitesConhecidas.md) |
| Solução de problemas | [Solução de problemas comuns](SolucaoProblemas.md) |

## Como ler esta Wiki

- Toda a documentação foi escrita a partir do comportamento real do código e dos
  testes — não há informações inventadas.
- Onde uma limitação ou não implementação existe, ela está registrada como tal,
  nunca como um recurso.
- Os arquivos são editados em `docs/wiki/` e sincronizados com a Wiki do GitHub.

## Conclusão

O OpenTxt é um editor de texto para Android que funciona offline, sem
permisos, usando o Storage Access Framework — os documentos nunca são copiados
para dentro do app.
