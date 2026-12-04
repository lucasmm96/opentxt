# Visão Geral e Objetivos

## O que é o OpenTxt

OpenTxt é um editor de texto simples para Android, focado em:

- **Editar arquivos no lugar** — sem importar, copiar ou duplicar.
- **Funcionar offline** — sem permissão de internet, sem rede.
- **Respeitar a privacidade** — sem contas, sem telemetria, sem anúncios.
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

Versão atual: `0.1.0` (`versionCode` 1). O app está em desenvolvimento ativo.
