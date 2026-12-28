# Ficha da loja (Store listing)

Onde: **Crescimento → Presença na loja → Ficha principal da loja**.
Limites da Google Play: nome até 30 caracteres, descrição curta até 80,
descrição completa até 4000.

O aplicativo suporta três idiomas (`values/`, `values-pt/`, `values-es/`), então
faz sentido preencher a ficha nos três. O idioma padrão da ficha é escolhido na
Play Console; o texto abaixo em português brasileiro é o candidato natural.

---

## Nome do aplicativo

```
OpenTxt
```

7 caracteres. O identificador interno do pacote continua
`io.github.lucasmm96.opentxt`, em minúsculas, e não aparece na ficha.

---

## Descrição curta

**Português (Brasil)** — 76 caracteres

```
Editor de texto offline: edite e salve arquivos .txt. Sem conta e sem login.
```

**English (en-US)** — 76 caracteres

```
Offline text editor: open, edit and save .txt files. No account, no sign-in.
```

**Español (es-ES)** — 74 caracteres

```
Editor de texto sin conexión: edita y guarda .txt. Sin cuenta ni registro.
```

Nenhuma das três menciona anúncios, e é de propósito: o campo tem 80 caracteres e
a Play já exibe o selo "Contém anúncios" a partir da declaração do Console (ver
`other-declarations.md`). O que **não** pode voltar é a negativa — "sem
anúncios", "no ads", "sin anuncios" —, que é o que está no ar hoje.

A primeira versão desta seção trocava "sem anúncios" por "sem rastreamento".
Também não se sustenta: o AdMob processa o identificador de publicidade, então
uma negativa de rastreamento no campo mais visível da ficha é a mesma
contradição que a negativa de anúncios, um passo adiante. Por isso as três
descrevem o que o app é — um editor offline, sem conta — e param aí. A
personalização de anúncios é assunto da política de privacidade, que explica
como limitá-la nas configurações do Android.

---

## Descrição completa

### Português (Brasil) — 3.814 caracteres

```
O OpenTxt é um editor de texto simples para Android. Ele abre, edita e salva arquivos de texto direto de onde eles estiverem, sem etapa de importação e sem criar uma biblioteca paralela dentro do aplicativo.

A edição funciona sem conexão com a internet. Não é preciso criar conta e não há login. O aplicativo exibe anúncios veiculados pelo Google AdMob — a única finalidade para a qual usa a rede.

COMO SEUS ARQUIVOS SÃO TRATADOS
Você escolhe o arquivo pelo seletor do próprio Android. O sistema concede acesso somente àquele arquivo, e o OpenTxt lê e grava nele. O conteúdo não é copiado para dentro do aplicativo: o arquivo continua exatamente onde estava, e ao salvar o conteúdo anterior daquele arquivo é substituído.

PRIVACIDADE
• O aplicativo não solicita nenhuma permissão perigosa de acesso a dados ou recursos do aparelho. Usa a internet apenas para pedir e exibir os anúncios do Google AdMob.
• Há anúncios, veiculados pelo Google AdMob. Fora isso, não há análise de uso, telemetria ou relatório de falhas.
• O conteúdo dos documentos é processado apenas no seu aparelho e não é enviado a servidores do desenvolvedor.
• Se você escolher salvar em um serviço de armazenamento externo, como uma pasta na nuvem, o arquivo é entregue ao provedor responsável por ele — como aconteceria em qualquer aplicativo do sistema. A escolha do provedor é sua, e vale a política de privacidade dele.
• O aplicativo guarda localmente apenas quatro informações: sua preferência de tema, sua escolha de idioma, se o tutorial de primeiro uso já foi exibido e uma lista dos últimos dez arquivos abertos, com o nome de cada um.
• O aplicativo está fora do backup automático do Google e da transferência entre aparelhos.

RECURSOS DE EDIÇÃO
• Editor em tela cheia com fonte monoespaçada, para colunas alinhadas
• Desfazer e refazer, com atalhos de teclado: Ctrl+Z, Ctrl+Shift+Z e Ctrl+Y
• Localizar e substituir, com opção de diferenciar maiúsculas de minúsculas
• Contagem de palavras, caracteres e linhas atualizada enquanto você digita
• Lista dos últimos dez arquivos, para reabrir rapidamente o que você estava editando
• Tema claro, escuro ou seguindo o sistema
• Abre arquivos enviados por outros aplicativos, pelo menu "Abrir com"

TELA INICIAL E AJUSTES
• Tela inicial com atalhos para criar um documento, abrir um arquivo e reabrir os recentes
• Tela de configurações com tema, idioma, tutorial, histórico de versões e política de privacidade
• Seletor de idioma: português, inglês, espanhol ou o idioma do aparelho, independente da configuração do sistema
• Tutorial de primeiro uso, que pode ser revisto a qualquer momento em Configurações
• Histórico de versões e política de privacidade dentro do aplicativo, sem abrir o navegador
• Barra do editor mais enxuta, com um único menu, deixando mais espaço para o nome do arquivo

ANÚNCIOS
• Um anúncio em tela cheia ao abrir o aplicativo, que pode ser fechado assim que aparece
• Um banner discreto no rodapé das telas
• Os anúncios são veiculados pelo Google AdMob. A política de privacidade, disponível dentro do próprio aplicativo, explica o que isso envolve e como limitar a personalização de anúncios nas configurações do Android.

CUIDADO COM OS ARQUIVOS
• A codificação do arquivo é preservada ao salvar: arquivos em UTF-8 e em UTF-16 com marca de ordem de bytes são regravados na mesma codificação.
• Um arquivo em codificação não reconhecida abre normalmente, mas não é sobrescrito — você escolhe onde salvar uma cópia em UTF-8.
• Cada gravação é conferida relendo o arquivo, para que o aplicativo não informe um salvamento que não aconteceu.
• Arquivos acima de 5 MB são recusados com uma mensagem, em vez de travarem o aplicativo.

IDIOMAS
Português, inglês e espanhol, escolhidos dentro do aplicativo — inclusive a opção de seguir o idioma do aparelho.
```

### English (en-US) — 3.348 caracteres

```
OpenTxt is a simple text editor for Android. It opens, edits and saves text files right where they live — no import step, and no parallel library created inside the app.

Editing works without an internet connection. There is no account to create and no login. The app shows ads served by Google AdMob — the only purpose for which it uses the network.

HOW YOUR FILES ARE HANDLED
You pick the file through Android's own file picker. The system grants access to that one file, and OpenTxt reads and writes it. Nothing is copied into the app: the file stays exactly where it was, and saving replaces the previous contents of that file.

PRIVACY
• The app requests no dangerous permission to access data or device features. It uses the internet only to request and show Google AdMob ads.
• There are ads, served by Google AdMob. Beyond them, no usage analytics, no telemetry, no crash reporting.
• Document content is processed only on your device and is not sent to the developer's servers.
• If you choose to save to an external storage service, such as a cloud folder, the file is handed to the provider that owns it — as it would be by any system app. The choice of provider is yours, and the provider's privacy policy applies.
• The app stores four things locally: your theme preference, your language choice, whether the first-run tour has already been shown, and a list of the last ten files you opened, including each file name.
• The app is excluded from Google's automatic backup and from device-to-device transfer.

EDITING
• Full-screen editor in a monospaced font, so columns line up
• Undo and redo, with keyboard shortcuts: Ctrl+Z, Ctrl+Shift+Z and Ctrl+Y
• Find and replace, with an option to match case
• Word, character and line counts updated as you type
• A list of the last ten files, to get back quickly to what you were editing
• Light, dark or follow-system theme
• Opens files sent by other apps through "Open with"

START SCREEN AND SETTINGS
• A start screen with shortcuts to create a document, open a file and reopen recent files
• A settings screen for theme, language, the tour, release notes and the privacy policy
• Language picker: Portuguese, English, Spanish, or the device language, independent of the system setting
• A first-run tour you can revisit at any time from Settings
• Release notes and the privacy policy inside the app, without opening a browser
• A leaner editor bar with a single menu, leaving more room for the file name

ADS
• A full-screen ad when the app opens, which can be closed as soon as it appears
• A small banner at the bottom of the screens
• The ads are served by Google AdMob. The privacy policy, available inside the app, explains what that involves and how to limit ad personalization in Android settings.

LOOKING AFTER YOUR FILES
• The file's encoding is preserved when saving: UTF-8 and UTF-16 files with a byte order mark are written back in the same encoding.
• A file in an unrecognised encoding opens normally but is never overwritten — you choose where to save a UTF-8 copy.
• Every write is confirmed by reading the file back, so the app never reports a save that did not happen.
• Files above 5 MB are refused with a message instead of freezing the app.

LANGUAGES
Portuguese, English and Spanish, chosen inside the app — including the option to follow the device language.
```

### Español (es-ES) — 3.874 caracteres

```
OpenTxt es un editor de texto sencillo para Android. Abre, edita y guarda archivos de texto justo donde están, sin paso de importación y sin crear una biblioteca paralela dentro de la aplicación.

La edición funciona sin conexión a internet. No hay que crear cuenta y no hay inicio de sesión. La aplicación muestra anuncios servidos por Google AdMob, el único uso que hace de la red.

CÓMO SE TRATAN TUS ARCHIVOS
Eliges el archivo con el selector del propio Android. El sistema concede acceso solo a ese archivo, y OpenTxt lo lee y lo escribe. El contenido no se copia dentro de la aplicación: el archivo sigue exactamente donde estaba y, al guardar, se sustituye el contenido anterior de ese archivo.

PRIVACIDAD
• La aplicación no solicita ningún permiso peligroso de acceso a datos ni a recursos del dispositivo. Usa internet solo para solicitar y mostrar los anuncios de Google AdMob.
• Hay anuncios, servidos por Google AdMob. Fuera de ellos, no hay análisis de uso, telemetría ni informes de fallos.
• El contenido de los documentos se procesa solo en tu dispositivo y no se envía a servidores del desarrollador.
• Si eliges guardar en un servicio de almacenamiento externo, como una carpeta en la nube, el archivo se entrega al proveedor responsable de él, como ocurriría con cualquier aplicación del sistema. La elección del proveedor es tuya y se aplica la política de privacidad de ese proveedor.
• La aplicación guarda localmente cuatro cosas: tu preferencia de tema, tu elección de idioma, si el tutorial de primer uso ya se mostró y una lista de los últimos diez archivos abiertos, con el nombre de cada uno.
• La aplicación queda excluida de la copia de seguridad automática de Google y de la transferencia entre dispositivos.

EDICIÓN
• Editor a pantalla completa con fuente monoespaciada, para alinear columnas
• Deshacer y rehacer, con atajos de teclado: Ctrl+Z, Ctrl+Shift+Z y Ctrl+Y
• Buscar y reemplazar, con opción de distinguir mayúsculas y minúsculas
• Recuento de palabras, caracteres y líneas actualizado mientras escribes
• Lista de los últimos diez archivos, para volver rápido a lo que estabas editando
• Tema claro, oscuro o según el sistema
• Abre archivos enviados por otras aplicaciones desde "Abrir con"

PANTALLA INICIAL Y AJUSTES
• Pantalla inicial con atajos para crear un documento, abrir un archivo y reabrir los recientes
• Pantalla de ajustes con tema, idioma, tutorial, historial de versiones y política de privacidad
• Selector de idioma: portugués, inglés, español o el idioma del dispositivo, independiente de la configuración del sistema
• Tutorial de primer uso, que puedes volver a ver cuando quieras desde Ajustes
• Historial de versiones y política de privacidad dentro de la aplicación, sin abrir el navegador
• Barra del editor más compacta, con un único menú, dejando más espacio para el nombre del archivo

ANUNCIOS
• Un anuncio a pantalla completa al abrir la aplicación, que se puede cerrar en cuanto aparece
• Un banner discreto en la parte inferior de las pantallas
• Los anuncios los sirve Google AdMob. La política de privacidad, disponible dentro de la propia aplicación, explica qué implica y cómo limitar la personalización de anuncios en los ajustes de Android.

CUIDADO DE TUS ARCHIVOS
• La codificación del archivo se conserva al guardar: los archivos UTF-8 y UTF-16 con marca de orden de bytes se reescriben en la misma codificación.
• Un archivo con codificación no reconocida se abre con normalidad, pero nunca se sobrescribe: eliges dónde guardar una copia en UTF-8.
• Cada escritura se comprueba releyendo el archivo, para que la aplicación no informe de un guardado que no ocurrió.
• Los archivos de más de 5 MB se rechazan con un mensaje en lugar de bloquear la aplicación.

IDIOMAS
Portugués, inglés y español, elegidos dentro de la aplicación — incluida la opción de seguir el idioma del dispositivo.
```

---

## Categoria e tags

- **Categoria:** Produtividade. Alternativa defensável: Ferramentas. A Play
  permite uma categoria por aplicativo; "Produtividade" é a que melhor descreve
  um editor de documentos.
- **Tags:** a Play Console oferece uma lista fechada e sugere termos a partir da
  descrição. Não é possível definir tags livremente. Termos que a descrição já
  sustenta: editor de texto, txt, bloco de notas, offline, produtividade.

## Novidades da versão (What's new)

Onde: na tela de envio da versão, campo **Novidades desta versão**. É um campo
**por idioma da ficha**, e a Play o limita a **500 caracteres**. A ficha está
publicada nos três idiomas (verificado na listagem pública em 27/12/2026), então
são três textos.

A versão publicada é a **0.1.0** — conferido na listagem pública em 27/12/2026
("Atualizado em 20 de dez. de 2026", versão 0.1.0). O próximo envio leva,
portanto, as novidades da **0.2.0, da 0.3.0 e da 0.3.1 juntas**. Os três blocos
abaixo já são essa lista combinada: **é o que vai no próximo envio**, não os
blocos separados por versão do fim desta seção.

> **Decisão do responsável (27/12/2026): pular da 0.1.0 direto para a 0.3.0**,
> sem publicar a 0.2.0 no intervalo. É o que os blocos combinados pressupõem, e
> o que torna a seção de blocos por versão apenas referência histórica.
>
> **A 0.3.1 entrou por cima (28/12/2026):** o build de release da 0.3.0 fechava
> assim que era aberto — o R8 removia construtores que o `androidx.work` e o
> `androidx.room` instanciam por reflexão —, então o `versionCode` subiu para
> **4** e o `versionName` para **0.3.1**. Os blocos abaixo foram refeitos para
> descrever a 0.3.1: o anúncio de abertura deixou de ser pulado na primeira
> abertura, o banner passou a valer em todas as telas e a política não registra
> mais se o app já foi aberto.

**Português (Brasil)** — 471 caracteres

```
- Anúncio em tela cheia ao abrir o app, fechável na hora.
- Banner discreto no rodapé de todas as telas.
- Correção do travamento que impedia o app de abrir.
- Política de privacidade atualizada: parceiro de anúncios, como cancelar a personalização e o fim do registro de primeira abertura.
- Tela inicial nova, com atalhos para novo documento, abrir arquivo e recentes.
- Configurações para tema, idioma, tutorial, novidades e privacidade.
- Barra do editor mais enxuta.
```

**English (en-US)** — 457 caracteres

```
- Full-screen ad on opening the app, closable right away.
- A discreet banner at the bottom of every screen.
- Fixed the crash that stopped the app from opening.
- Privacy policy updated: the ad partner, how to opt out of personalization, and the end of the first-launch flag.
- A new start screen with shortcuts for a new document, opening a file and recent files.
- Settings for theme, language, the tour, release notes and privacy.
- A leaner editor bar.
```

**Español (es-ES)** — 483 caracteres

```
- Anuncio a pantalla completa al abrir la app, cerrable enseguida.
- Un banner discreto al pie de todas las pantallas.
- Corrección del cierre inesperado que impedía abrir la app.
- Política de privacidad actualizada: socio publicitario, cómo cancelar la personalización y el fin del registro de primera apertura.
- Pantalla inicial con atajos a documento nuevo, abrir archivo y recientes.
- Ajustes para tema, idioma, tutorial, novedades y privacidad.
- Barra del editor más ligera.
```

### Pronto para colar (formato por idioma da Console)

A Console pede um campo por idioma. Este bloco é o mesmo texto acima, já no
formato de colagem:

```
<pt-BR>
- Anúncio em tela cheia ao abrir o app, fechável na hora.
- Banner discreto no rodapé de todas as telas.
- Correção do travamento que impedia o app de abrir.
- Política de privacidade atualizada: parceiro de anúncios, como cancelar a personalização e o fim do registro de primeira abertura.
- Tela inicial nova, com atalhos para novo documento, abrir arquivo e recentes.
- Configurações para tema, idioma, tutorial, novidades e privacidade.
- Barra do editor mais enxuta.
</pt-BR>
<en-US>
- Full-screen ad on opening the app, closable right away.
- A discreet banner at the bottom of every screen.
- Fixed the crash that stopped the app from opening.
- Privacy policy updated: the ad partner, how to opt out of personalization, and the end of the first-launch flag.
- A new start screen with shortcuts for a new document, opening a file and recent files.
- Settings for theme, language, the tour, release notes and privacy.
- A leaner editor bar.
</en-US>
<es-ES>
- Anuncio a pantalla completa al abrir la app, cerrable enseguida.
- Un banner discreto al pie de todas las pantallas.
- Corrección del cierre inesperado que impedía abrir la app.
- Política de privacidad actualizada: socio publicitario, cómo cancelar la personalización y el fin del registro de primera apertura.
- Pantalla inicial con atajos a documento nuevo, abrir archivo y recientes.
- Ajustes para tema, idioma, tutorial, novedades y privacidad.
- Barra del editor más ligera.
</es-ES>
```

As tags delimitadoras não entram no campo de cada idioma; só o conteúdo conta
para o limite de 500 caracteres.

### Blocos por versão (referência histórica)

Os recortes abaixo valeriam se a 0.2.0 fosse publicada antes, ou se a 0.3.0
fosse enviada sozinha. Com a decisão de pular da 0.1.0 para a 0.3.0, **não são
usados**: o envio usa os blocos combinados acima. Ficam registrados porque o
histórico embutido no app lista as versões separadas e porque servem de modelo
caso um envio futuro precise de recorte por versão.

**Só a 0.3.1** — 222 caracteres

```
- Correção do travamento que impedia o app de abrir.
- Anúncio de abertura em toda abertura, inclusive na primeira.
- Banner no rodapé de todas as telas.
- Política de privacidade: o app não registra mais se já foi aberto.
```

**Só a 0.3.0** — 236 caracteres

```
- Anúncio em tela cheia ao abrir o app, fechável na hora e pulado na primeira abertura.
- Banner discreto no rodapé da maioria das telas.
- Política de privacidade atualizada, com o parceiro de anúncios e como cancelar a personalização.
```

**Só a 0.2.0** — 453 caracteres

```
- Tela inicial com atalhos para novo documento, abrir arquivo e recentes.
- Tela de configurações para tema, idioma, tutorial, novidades e política de privacidade.
- Seletor de idioma: português, espanhol e inglês, independente do aparelho.
- Tutorial de primeiro uso.
- Histórico de versões e política de privacidade dentro do app.
- Barra do editor mais enxuta, com mais espaço para o nome do arquivo.
- Botão de voltar na gaveta de arquivos recentes.
```

### Regras que valem para qualquer envio

- Os textos espelham o histórico embutido no aplicativo
  (`values/changelog.xml`, `values-pt/changelog.xml`, `values-es/changelog.xml`).
  As duas listas precisam descrever a mesma versão — nenhuma deve anunciar algo
  que a outra não tenha. O histórico embutido mostra as versões **separadas**
  (0.3.1, 0.3.0, 0.2.0, 0.1.0), o que é coerente: ele é um histórico, enquanto o
  campo da Play é o que mudou desde a versão que o usuário tem instalada.
- A lista embutida em português na 0.2.0 tinha 528 caracteres, acima do limite
  da Play; por isso o campo da Play usa uma versão condensada dela.
- O campo é texto simples: a Play não renderiza Markdown. As linhas começam com
  `- ` por legibilidade, não viram lista com marcador.
- Para a primeira publicação (0.1.0), o texto usado foi `Primeira versão.`

### A ficha publicada ainda diz que o app não tem anúncios

Pendência que **precisa entrar no mesmo envio**, senão a ficha contradiz o
aplicativo: a listagem no ar (0.1.0) afirma "sem anúncios" nos três idiomas.

| Onde | Texto no ar hoje | Texto já corrigido neste documento |
|---|---|---|
| Descrição curta pt-BR | "…sem conta e **sem anúncios**" | "Editor de texto offline: edite e salve arquivos .txt. Sem conta e sem login." |
| Descrição curta en | "No account, **no ads**" | "Offline text editor: open, edit and save .txt files. No account, no sign-in." |
| Descrição curta es | "…guarda archivos **sin anuncios**" | "Editor de texto sin conexión: edita y guarda .txt. Sin cuenta ni registro." |
| Descrição completa pt-BR | "não há login e **não há anúncios**" e "**não possui acesso à internet**" | "O aplicativo exibe anúncios veiculados pelo Google AdMob — a única finalidade para a qual usa a rede" |
| Descrição completa pt-BR | "**Não há anúncios**, análise de uso, telemetria…" | "Há anúncios, veiculados pelo Google AdMob. Fora isso…" |
| Descrição completa pt-BR | a descrição no ar não tem seção de tela inicial, ajustes, tutorial nem seletor de idioma | seção **TELA INICIAL E AJUSTES**, mais a seção **ANÚNCIOS** |
| Descrição completa en/es | mesmas afirmações ("no ads", "no internet access") | mesmas correções, nos textos de cada idioma |

As descrições corrigidas estão na seção **Descrição curta** e **Descrição
completa** acima, prontas para colar. Como a declaração de anúncios no Play
Console também precisa passar a "contém anúncios" (ver `other-declarations.md`),
as duas mudanças devem ir no mesmo envio.

## Afirmações de privacidade — o que foi deliberadamente evitado

Estas formulações foram descartadas por não serem sustentadas pelo código:

| Não usar | Por quê | O que o texto diz |
|---|---|---|
| "Não usa nenhuma permissão" | O acesso a arquivos existe e passa pelo Storage Access Framework e por concessões de URI | "não solicita nenhuma permissão de acesso a dados ou recursos do aparelho" |
| "Nenhum dado é enviado a nenhum servidor" | Se o usuário escolher um provedor em nuvem, o conteúdo gravado chega a esse provedor | O texto separa a ausência de servidores próprios da entrega ao provedor escolhido pelo usuário |
| "Não guarda nenhuma informação" | Guarda quatro itens: preferência de tema, escolha de idioma, se o tutorial já foi exibido e até dez registros de arquivos recentes, com nome e data | A descrição informa exatamente esses quatro itens |
| "Sem anúncios" / "sem rastreamento de terceiros" / "sem rastreamento" | O aplicativo exibe anúncios do Google AdMob, que processa o identificador de publicidade | A descrição diz que há anúncios do Google AdMob e remete à política de privacidade. A negativa simples ("sem rastreamento"), que a descrição curta chegou a propor, cai na mesma objeção — ver a nota em **Descrição curta** |
| "100% seguro" / "criptografia" | O aplicativo não acrescenta criptografia própria | O texto não faz afirmação alguma sobre isso |
