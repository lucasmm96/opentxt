[[Português|LimitesConhecidas]] · [[English|en-LimitesConhecidas]] · [[Español|es-LimitesConhecidas]]

# Limitações Conhecidas

Estas são limitações reais e documentadas do app, com base no código:

## 1. Documentos > 100.000 caracteres não sobrevivem à morte do processo

- **Causa**: `Bundle` tem limite ~1 MB. A `String` Java usa 2 bytes/caractere → 100.000 caracteres ≈ 200 KB (UTF-16). O código deliberadamente não persiste textos acima de 100.000 caracteres no `SavedStateHandle` (`MAX_PERSISTED_CHARS = 100_000`).
- **Efeito**: rotação de tela funciona (estado na memória do processo). Morte do processo (Android mata o app em background) perde o conteúdo em memória. O URI, nome e encoding são restaurados, mas o texto volta vazio.
- **Solução futura (não implementada)**: spill da cópia de trabalho para um arquivo de cache.

## 2. Documentos > 5 MiB não podem ser abertos

- **Causa**: `MAX_DOCUMENT_BYTES = 5 * 1024 * 1024`. O texto inteiro é um `String` no editor, espelhado no ViewModel, copiado a cada tecla pelo contador. 5 MiB mantém o pico de memória em ~40–60 MB, cabendo em dispositivos de ~128 MB de heap.
- **Efeito**: arquivo recusado na abertura (mensagem de erro). Entrada não é removida dos recentes (arquivo intacto).
- **Alternativa**: nenhum — não há streaming/paginação.

## 3. Codificações sem BOM são somente leitura

- **Causa**: sem BOM, o app não tem como saber com certeza qual era a codificação original. Adivinhar errado corromperia o arquivo.
- **Efeito**: o app abre como `UnknownEncoding`, usa o mapeamento Windows-1252 sobre ISO-8859-1 para exibir o texto. O usuário pode editar, mas só pode salvar via "Save as" (sempre UTF-8). O arquivo original não é alterado.
- **Alternativa**: converter o arquivo para UTF-8 (Save as) e reabrir.

## 4. Busca é literal apenas

- **Causa**: `SearchReplace` não tem regex, não tem next/previous match navigation, não destaca matches no texto.
- **Efeito**: o usuário pode buscar e substituir texto literal, com opção de case-sensitive. Sem suporte a regex ou navegação de match.
- **Alternativa**: usar outra ferramenta para regex.

## 5. Sem backup/versionamento

- **Causa**: o app sobrescreve o arquivo original. Não há histórico de versões, não há backup automático.
- **Efeito**: ao salvar, o conteúdo anterior é perdido.
- **Alternativa**: manter cópias de segurança manualmente (ver seção 9.2 da política de privacidade).

## 6. Recentes dependem de grants persistentes

- **Causa**: o app usa `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. Se o provedor não suportar, a permissão morre com a Activity.
- **Efeito**: arquivos recentes podem falhar ao reabrir mais tarde. O pruning detecta e remove as entradas.
- **Alternativa**: não há — depende do provedor.

## 7. Sem sincronização em nuvem

- **Causa**: o app não tem conta nem backend próprio. A rede é usada apenas
  para pedir e exibir os anúncios do Google AdMob.
- **Efeito**: nenhuma sincronização de arquivos ou configurações entre dispositivos.
- **Alternativa**: não há.

## 8. Sem suporte a codificações asiáticas

- **Causa**: sem BOM, o app só suporta UTF-8 e Windows-1252/ISO-8859-1. Não há Shift-JIS, GBK, EUC-KR, Big5, EBCDIC, etc.
- **Efeito**: arquivos legados asiáticos sem BOM abrem como UnknownEncoding com caracteres incorretos.
- **Alternativa**: salvar em UTF-8 em outra ferramenta e reabrir.

## 9. Recentes limitados a 10 itens

- **Causa**: `MAX_ENTRIES = 10` no `RecentFilesRepository`.
- **Efeito**: após 10 arquivos, o mais antigo é descartado.

## 10. Sem highlight de busca

- **Causa**: não há renderização de highlight de ocorrências no editor.
- **Efeito**: o usuário não vê onde os matches estão no texto.

## 11. Sem atalhos de navegação de matches

- **Causa**: não há next/previous match.
- **Efeito**: o usuário não pode pular entre ocorrências.

## 12. Dependência de provedores compatíveis

- **Causa**: provedores SAF que não implementam `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` ou não reportam tamanho podem ter problemas.
- **Efeito**: recents podem falhar; limites de tamanho podem não ser aplicados antes da leitura.

## 13. O espelho do texto no ViewModel tem custo por tecla

- **Causa**: toda mudança no `TextFieldState` é convertida em `String` e enviada ao
  ViewModel (`EditorScreen.kt:140`), para que contadores e a flag *dirty* fiquem
  vivos. As funções de contagem em si (`countWords`/`countLines`,
  `EditorViewModel.kt:478-501`) são de passada única e não alocam — o custo está
  no `toString()` do buffer inteiro, não na contagem.
- **Efeito**: em documentos multi-megabyte, pode haver lag de UI. O código
  documenta isso como "custo remanescente".