[[Português|Overview]] · [[English|en-Overview]] · [[Español|es-Overview]]

# Visão Geral e Objetivos

## O que é o OpenTxt

OpenTxt é um editor de texto simples para Android, focado em:

- **Editar arquivos no lugar** — sem importar, copiar ou duplicar.
- **Funcionar offline para a edição** — a rede só é usada para pedir e exibir anúncios.
- **Respeitar a privacidade** — sem contas, sem telemetria; os anúncios são veiculados pelo Google AdMob.
- **Ser leve** — mínimo de dependências, UI em Jetpack Compose + Material 3.

## Problema que resolve

A maioria dos editores de texto Android exige permissões amplas de armazenamento
(`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`) ou copia os arquivos para
uma área privada do app. O OpenTxt usa o **Storage Access Framework (SAF)** do
Android: o usuário escolhe o arquivo via seletor do sistema, o Android concede
permissão apenas para aquele arquivo, e o app lê/escreve diretamente no local
original.

## Público-alvo

Qualquer pessoa que precise editar arquivos de texto plano no Android:
notas, código, configurações, Markdown, CSV, logs, scripts.

## Não-objetivos

- Sincronização em nuvem
- Backup/versionamento automático
- Formatação rica (RTF, DOCX)
- Expressões regulares na busca
- Colaboração em tempo real

## Estado do projeto

Versão atual: `0.2.0` (`versionCode` 2), em desenvolvimento ativo.

A versão 0.2.0 organizou o app em telas: tela inicial com novo documento, abrir
arquivo e arquivos recentes; tela de configurações; seletor de idioma
(português, espanhol e inglês, independente do idioma do aparelho); tutorial de
primeiro uso; e histórico de versões e política de privacidade dentro do app. O
histórico de versões fica em `res/values*/changelog.xml` e é exibido em
**Configurações → Novidades**.

O app está publicado na Google Play
(`io.github.lucasmm96.opentxt`), na versão **0.1.0**. A 0.2.0 já está no
repositório e tem a ficha preparada em `docs/play-store/`, mas ainda não foi
enviada à loja — ver [Processo de release e publicação](Release).

> A ficha da loja é independente do código: o que está publicado é a versão que
> passou pelo Play Console, não necessariamente a que está em `main`.
