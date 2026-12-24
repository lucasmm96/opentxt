# Materiais para a Google Play — OpenTxt

Documentação de apoio ao preenchimento do Google Play Console. Nada aqui faz
parte do aplicativo: nenhum destes arquivos é empacotado no APK/AAB.

Os **arquivos gráficos** ficam em `store/`, com README próprio.

## Arquivos

| Arquivo | Assunto | Onde é usado no Play Console |
|---|---|---|
| `store-listing.md` | Nome, descrição curta e descrição completa (pt-BR, en, es) | **Crescimento → Presença na loja → Ficha principal da loja** |
| `data-safety.md` | Análise técnica dos fluxos de dados e respostas do formulário | **Política e programas → Conteúdo do app → Segurança dos dados** |
| `content-rating.md` | Guia para o questionário de classificação indicativa | **Política e programas → Conteúdo do app → Classificação de conteúdo** |
| `target-audience.md` | Faixas etárias e público-alvo | **Política e programas → Conteúdo do app → Público-alvo e conteúdo** |
| `other-declarations.md` | Anúncios, acesso ao app, contato e demais declarações | **Política e programas → Conteúdo do app** (várias seções) |
| `checklist.md` | Checklist consolidado até a produção | — |
| `sources.md` | Fontes oficiais consultadas, com data | — |

## Pronto para copiar e colar

- `store-listing.md` — as três descrições curtas e as três descrições completas,
  com a contagem de caracteres conferida.
- `data-safety.md` — a tabela de respostas recomendadas do formulário.
- `content-rating.md` — a tabela de respostas do questionário IARC.
- `target-audience.md` — a faixa etária recomendada.
- `other-declarations.md` — a resposta de cada declaração.

## Depende de confirmação do responsável

Levantadas durante a análise; a justificativa está em `checklist.md`, seção
"Informações que precisam de confirmação".

1. **Tipo e data de criação da conta de desenvolvedor** — determina se o teste
   fechado obrigatório (12 testadores por 14 dias) se aplica.
2. **E-mail de contato da ficha** — a política usa
   `contato.lmmapps@outlook.com.br`; confirmar se é o mesmo da ficha.
3. **Nome do desenvolvedor exibido na Play** — "Lucas Menezes" é o nome na
   política; a Play exibe o nome da conta, que pode diferir.
4. **Países/regiões de distribuição** — define obrigações adicionais, como a
   declaração de *trader status* para UE/Reino Unido.
5. **`versionName` `0.2.0` (`versionCode` 2)** — já definido no código; a decisão
   pendente é se o primeiro lançamento público deve sair como `1.0.0`.
6. **Site oficial** — opcional na ficha; a Play aceita apenas o e-mail.

## Convenções

- Documentos em português brasileiro, exceto os textos de ficha em outros
  idiomas, que aparecem no idioma de destino.
- Toda afirmação sobre o aplicativo foi conferida no código na data indicada em
  `sources.md`. Onde não foi possível confirmar, o texto diz isso explicitamente
  em vez de supor.
