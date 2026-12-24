[[Português|SolucaoProblemas]] · [[English|en-SolucaoProblemas]] · [[Español|es-SolucaoProblemas]]

# Solução de Problemas Comuns

## Arquivo não abre: "Could not open the file."

### Causas prováveis

1. **Arquivo não existe mais** (deletado pelo usuário ou outro app).
2. **Permissão expirada** (recent file com grant que morreu).
3. **Arquivo maior que 5 MiB** (recusado automaticamente, mas com a mensagem
   própria `The file is too large to open. The limit is 5 MB.` — ver
   [Limites de Tamanho](LimitesTamanho)).
4. **Provedor não suporta openInputStream** (erro ao ler).

### Soluções

1. Verifique se o arquivo ainda existe no provedor (outros apps podem abri-lo).
2. Remova o item da lista de recentes e abra novamente via seletor de arquivos.
3. Se for um arquivo grande, abra um menor ou divida-o.
4. Se for um arquivo codificado em legacy sem BOM, tente "Save as" → UTF-8 primeiro.

## Não consigo salvar: "Could not save the file" + "Save as"

### Causas prováveis

1. **Documento sem URI** (novo documento ainda sem salvar).
2. **Código não reconhecido** (arquivo aberto em UnknownEncoding → só Save as).
3. **Falha na confirmação** (DocumentWriter detectou que o provedor não leu de volta os mesmos bytes — prob. sem espaço em disco).

### Soluções

1. Novo documento → Save as → escolha um local.
2. Arquivo legacy → Save as → grava em UTF-8 (novo arquivo).
3. Verificar espaço em disco. Se o problema persistir, tentar outro local.

## Texto some após fechar e reabrir o app

### Causa provável

Documento tem **mais de 100.000 caracteres** e o app não persiste o texto acima desse limite no `SavedStateHandle` (proteção do `Bundle` ~1 MB).

### Solução

- Se o documento é importante, **"Save as"** para um novo local (isso já persiste o texto).
- Ou dividir o documento em partes menores.
- Documentos abaixo de 100.000 caracteres funcionam normalmente (salva/restora via SavedStateHandle).

## Texto não corresponde após abrir arquivo legado

### Causa provável

Arquivo sem BOM foi aberto em `UnknownEncoding` — o mapeamento Windows-1252 sobre ISO-8859-1 pode não reproduzir exatamente os bytes originais. As cinco posições indefinidas (`0x81`, `0x8D`, `0x8F`, `0x90`, `0x9D`) mantêm o caractere de controle ISO-8859-1.

### Solução

1. Fazer **Save as** → grava em UTF-8.
2. Reabrir o novo arquivo UTF-8 → texto deve aparecer correto.
3. Se ainda houver caracteres incorretos, o arquivo original pode ter usado uma codificação que o app não suporta (asiática, EBCDIC, etc.).

## Recentes lista arquivos que não abrem

### Causa provável

O arquivo foi movido/deletado ou a permissão do Android expirou.

### Solução

1. Abrir o drawer de recentes.
2. O app automaticamente remove os itens ilegíveis ao abrir (pruning).
3. Manual: remover o item com o ícone ✕.
4. Reabrir o arquivo via seletor de arquivos para gerar uma nova permissão.

## Atalho Ctrl+Z não funciona

### Causa provável

- O foco não está no editor (está em outro Compose element).
- O editor acabou de ser aberto (`clearHistory()` limpa a história após substituição em massa).

### Solução

1. Certifique-se de que o cursor está no campo de edição.
2. Após abrir um novo arquivo, esperar algumas operações para a história ser populada novamente.

## App não lembra tema após reinicialização

### Causa provável

O tema pode ter sido corrompido no DataStore, ou o usuário pode ter alterado nas configurações do Android.

### Solução

1. Ir nas configurações do Android > Aplicativos > OpenTxt > Armazenar e limpar dados.
2. Reabrir o app e escolher o tema novamente.

## Busca não encontra nada

### Causa provável

- O termo de busca não existe no documento.
- Sensibilidade a maiúsculas/minúsculas não está configurada como esperava o usuário.

### Solução

1. Verificar se o termo existe no documento.
2. Marcar/desmarcar "Diferenciar maiúsculas e minúsculas" conforme necessário.

## Tema dinâmico (Material You) afeta contraste

### Causa provável

O papel de parede do usuário gerou uma paleta de cores com baixo contraste em certos componentes.

### Solução

1. Alternar manualmente entre Claro/Escuro nas configurações do app.
2. O app não tem controle sobre a paleta gerada pelo sistema.

## Eu excluí um arquivo da lista de recentes e agora o acesso não funciona mais

### Causa provável

**Remover da lista de recentes NÃO revoga a autorização de acesso** do Android ao arquivo. São duas coisas distintas.

### Solução

1. Se precisar revogar a permissão: nas configurações do Android > permissões > acesso a arquivos do OpenTxt, revogar.
2. Se só quiser remover da lista: o ícone ✕ no drawer remove apenas o registro.
3. O app ainda pode ler/gravar o arquivo se a permissão do Android ainda estiver válida.

## Mudanças não salvas aparecem mesmo após salvar

### Causa provável

- O `isDirty` usa comparação `text != savedText`. Se o usuário continuou digitando enquanto o write estava em andamento, `savedText` será atualizado após o write, mas `text` terá as novas alterações, mantendo `isDirty = true`.

### Solução

1. Digitar de volta ao conteúdo salvo (a comparação `text != savedText` volta a
   dar falso e o aviso desaparece).
2. Descartar alterações via diálogo (ou aceitar o aviso se houver mudanças novas).

## O app consome muita memória em documentos grandes

### Causa provável

Documento grande (> 1 MiB) carrega todo o texto como `String` no editor e no ViewModel, multiplicando o uso de memória.

### Solução

1. Fechar o documento grande e abrir um menor.
2. Não há modo de streaming/paginação — a arquitetura carrega o todo em memória.

## Não consigo encontrar o arquivo depois de instalado update

### Causa provável

Updates via Play Console substituem os arquivos do app, mas **não** afetam arquivos externos (SAF). O acesso aos documentos permanece.

### Solução

Nenhum — os documentos continuam no local original. Só reinstale se quiser resetar preferências do app.

## Outros

- Se o problema for do **emulador** e não do app — boot lento, `device offline`,
  `adb devices` vazio, snapshot corrompido — ver
  [Emulador Android para teste manual](Emulador).
- Se o app travar (crash), reinstalá-lo pode limpar o DataStore corrompido.
- Se o tema sumiu, verificar se não está em "Seguir sistema".
- Se o app perguntar permissão para acessar arquivos novamente: ir em Configurações > Aplicativos > OpenTxt > Permissões > Acesso a arquivos e conceder novamente.