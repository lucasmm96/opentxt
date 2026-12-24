[[Português|Emulador]] · [[English|en-Emulador]] · [[Español|es-Emulador]]

# Emulador Android para Teste Manual

## Visão geral

O emulador serve para **teste manual** do OpenTxt: navegação, verificação de
comportamento e reprodução de bugs que os testes unitários não cobrem (ver
[Testes](Testes)). O roteiro do que conferir a cada execução — incluindo as
telas novas (inicial, configurações, tutorial de primeira execução, novidades e
política de privacidade) — está nessa mesma página; este guia cuida de preparar
e operar o emulador.

Este guia assume uma máquina **sem toolchain de build** — sem JDK, Gradle,
`build-tools` ou `platforms`. Nesse cenário, o APK é gerado em outro ambiente
(o dev container do Codespaces ou a máquina de build, ver
[Desenvolvimento](Desenvolvimento) e [Build](Build)) e chega aqui pronto
para ser instalado. Nada impede compilar na mesma máquina do emulador: basta
ter o JDK 21 e o Android SDK descritos em [Desenvolvimento](Desenvolvimento).

> O dev container do projeto **não** provisiona emulador nem system images: o
> `.devcontainer/setup-android-sdk.sh` instala apenas `platform-tools`,
> `platforms;android-37.2` e `build-tools;36.0.0`. O AVD descrito aqui é criado
> fora dele, com o `sdkmanager` da própria máquina.

Os comandos são mostrados em **PowerShell (Windows)**. Em macOS ou Linux, troque
`$env:LOCALAPPDATA\Android\Sdk` por `$ANDROID_HOME` (ou `~/Android/Sdk`) e use
`adb` / `emulator` sem o sufixo `.exe`.

## Pré-requisitos

- `cmdline-tools` (para `sdkmanager` / `avdmanager`), `emulator` e
  `platform-tools` (`adb`) — nada além disso é necessário para testar;
- uma system image com Google APIs, na arquitetura do host (`x86_64` em PCs,
  `arm64-v8a` em Apple Silicon);
- um AVD criado a partir dessa imagem.

> O emulador **não** precisa do JDK nem do Gradle. Instalar o Android Studio é
> uma forma cômoda de obter tudo, mas não é obrigatório — o SDK de linha de
> comando basta.

### Variáveis usadas nos comandos

Os trechos abaixo assumem estas variáveis, definidas uma vez na sessão do
PowerShell:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"
```

O `applicationId` do build debug carrega o sufixo `.debug` (ver
[Build](Build)), então ele convive com um release instalado. Se os comandos
não encontrarem o app, confirme o pacote com
`& $adb shell pm list packages | Select-String opentxt`.

### Criar o ambiente do zero

Os identificadores exatos dos pacotes variam conforme a revisão do SDK; liste os
disponíveis antes de instalar:

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$sdkmanager = "$sdk\cmdline-tools\latest\bin\sdkmanager.bat"
$avdmanager = "$sdk\cmdline-tools\latest\bin\avdmanager.bat"

& $sdkmanager --list | Select-String "system-images;android-37"

& $sdkmanager "emulator" "platform-tools" `
    "system-images;android-37.0;google_apis;x86_64"

& $avdmanager create avd -n $avd `
    -k "system-images;android-37.0;google_apis;x86_64" -d pixel_8
```

> A imagem do emulador não precisa coincidir com o `compileSdk` do projeto
> (37.2): o app tem `minSdk` 26 e `targetSdk` 36, então qualquer imagem de API 36
> ou superior executa a build atual. `system-images;android-37.0;google_apis;x86_64`
> e o perfil `-d pixel_8` existem no repositório do SDK e bastam.

O nome `OpenTxt_API37` (valor de `$avd`) é apenas uma convenção — só precisa ser
o mesmo nos demais comandos. `avdmanager list device` mostra os perfis de
dispositivo disponíveis para o parâmetro `-d`.

## Componentes instalados

Ordens de grandeza de espaço em disco, úteis para dimensionar a máquina:

| Componente | Caminho típico | Tamanho |
|---|---|---|
| Android SDK | `%LOCALAPPDATA%\Android\Sdk` | alguns GB |
| Android Emulator | `<sdk>\emulator` | ~1 GB |
| platform-tools (`adb`) | `<sdk>\platform-tools` | dezenas de MB |
| System image | `<sdk>\system-images\...` | ~5 GB |
| AVD | `%USERPROFILE%\.android\avd` | ~6 GB |

> O SDK não exige variáveis de ambiente. Se `adb` e `emulator` não estiverem no
> `PATH`, use o caminho completo — é o que este guia faz.

## Aceleração de hardware

O emulador precisa de aceleração; sem ela o boot é lento a ponto de inviabilizar
o teste.

| Plataforma | Acelerador |
|---|---|
| Windows com Hyper-V / WSL2 / Docker Desktop ativos | **WHPX** |
| Windows sem hypervisor | AEHD ou HAXM (descontinuado) |
| macOS | Hypervisor.framework |
| Linux | KVM (`/dev/kvm` acessível) |

Com o hypervisor do Windows em execução, AEHD e HAXM não funcionam — a
aceleração precisa ser via WHPX, que acompanha o Hyper-V. Confirme antes de
culpar o emulador:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -accel-check
# -> WHPX(10.0.xxxxx) is installed and usable.
```

## Configuração do AVD

Valores que funcionam bem para o OpenTxt:

| Item | Valor |
|---|---|
| Nome | `OpenTxt_API37` (livre — só precisa ser consistente nos comandos) |
| Perfil de dispositivo | Pixel 8 (ou equivalente) |
| Android | 17 (API 37), tag `google_apis` |
| Arquitetura | `x86_64` no PC, `arm64-v8a` no Mac |
| Resolução | 1080 × 2400, 420 dpi |
| RAM | 4 GB |
| Núcleos | 4 |
| Partição de dados | 6 GB |
| Play Store | não incluída |
| Diretório | `%USERPROFILE%\.android\avd\OpenTxt_API37.avd` |

> A imagem da API 37 impõe um mínimo de **4096 MB** de RAM. O emulador ignora
> valores menores — o log registra `Increasing RAM size to 4096MB`. Não é
> configurável.

## Iniciar e encerrar

```powershell
& $emu -avd $avd     # iniciar
& $adb emu kill      # encerrar
```

Encerrar sempre pelo X da janela ou pelo `emu kill` — nunca matando o processo
pelo Gerenciador de Tarefas. O encerramento limpo salva o snapshot; matar à força
pode corrompê-lo e forçar um boot frio.

Tempos de boot típicos (variam com CPU, disco e RAM do host):

| Cenário | Tempo |
|---|---|
| Boot frio (sem snapshot) | ~2 min |
| Boot a partir do snapshot | ~20 s |

O emulador mantém alguns GB de RAM ocupados mesmo parado. Como voltar do
snapshot custa poucos segundos, vale fechá-lo entre sessões.

## Snapshot (quick boot)

O quick boot não reinicia o Android — ele congela e descongela a máquina virtual
inteira. Consequências práticas:

- O app volta no estado em que foi deixado: mesmo PID, mesmo arquivo aberto, mesmo scroll.
- Bom para retomar uma sessão de teste; ruim para testar fluxo de primeiro uso.
- O tutorial de primeira execução é estado como qualquer outro: ele só aparece
  enquanto a flag `has_seen_tutorial` não estiver gravada, então o quick boot
  **não** o traz de volta. Para revê-lo, é preciso `pm clear` (ou `-wipe-data`).

```powershell
& $adb shell am force-stop $pkg               # app volta do zero
& $emu -avd $avd -no-snapshot-load            # boot frio, Android do zero
& $emu -avd $avd -wipe-data                   # aparelho virgem (apaga tudo)
```

O snapshot de RAM ocupa alguns GB dentro do AVD, e os dados do usuário mais
alguns. Ambos crescem com o uso. Periodicamente vale um `-wipe-data` seguido de
reinstalação do APK, para não testar sobre um ambiente acumulado.

## Instalar e atualizar o APK

Aponte `$apk` para o APK gerado pelo ambiente de build (por exemplo,
`app/build/outputs/apk/debug/app-debug.apk`).

| Objetivo | Comando |
|---|---|
| Instalar / atualizar (mantém dados) | `& $adb install -r $apk` |
| Rebaixar para versão mais antiga | `& $adb install -r -d $apk` |
| Limpar dados do app | `& $adb shell pm clear $pkg` |
| Desinstalar | `& $adb uninstall $pkg` |
| Ver versão instalada | `& $adb shell dumpsys package $pkg` |

`pm clear` apaga os dados sem desinstalar — mais rápido que o ciclo
uninstall/install quando se quer testar o primeiro uso, inclusive para rever o
tutorial de primeira execução.

Arrastar e soltar também funciona: arraste o `.apk` para dentro da janela do
emulador e ele instala sozinho, sem terminal.

## Navegação no emulador

O mouse equivale ao dedo: clique = toque, clique e arraste = swipe, segurar =
toque longo, duplo clique = duplo toque. Manter **Ctrl** pressionado ativa o
gesto de pinça.

A **barra lateral direita** traz os botões do aparelho: power, volume, rotacionar,
tirar screenshot, zoom, voltar, home e recentes.

O botão **⋮ (More)** abre as **Extended Controls**:

| Painel | Para que serve |
|---|---|
| Location | Simular GPS (coordenada fixa ou rota em movimento) |
| Battery | Nível, estado de carga, temperatura |
| Cellular / Phone | Tipo de rede, sinal, chamadas e SMS simulados |
| Microphone | Áudio de entrada |
| Fingerprint | Biometria |
| Virtual sensors | Acelerômetro, giroscópio, orientação |
| Snapshots | Salvar e carregar snapshots nomeados |
| Help | Lista completa de atalhos |

Para a lista completa de atalhos de teclado, pressionar **`F1`** dentro do
emulador. Um atalho documentado explicitamente é `Ctrl+M` (botão Menu).

O emulador **não** oferece hardware virtual para Bluetooth, NFC, inserção/ejeção
de cartão SD, fones conectados e USB.

## Diagnóstico: screenshots e logs

Como o app pode ser construído em outro ambiente, screenshot e logcat são a
forma mais eficaz de reportar um bug.

### Screenshot

```powershell
& $adb shell screencap -p /sdcard/bug.png
& $adb pull /sdcard/bug.png "$env:USERPROFILE\Desktop\bug.png"
```

> Não usar `adb exec-out screencap -p > arquivo.png` no PowerShell: o
> redirecionamento binário do PowerShell 5.1 corrompe o PNG. O método acima
> (capturar no guest e trazer com `pull`) produz um arquivo válido.

### Logs do app

O logcat completo do Android é muito verboso. Filtrar pelo processo do app:

```powershell
$p = (& $adb shell pidof -s $pkg).Trim()
& $adb logcat --pid=$p
```

| Objetivo | Comando |
|---|---|
| Só erros | `& $adb logcat *:E` |
| Só crashes | `& $adb logcat -b crash -d` |
| Limpar o buffer antes de reproduzir | `& $adb logcat -c` |

Rotina: `logcat -c` → reproduzir o bug → `logcat -d` → copiar o trecho relevante.

> Não usar `2>&1` com o `adb` no PowerShell — ele envolve a saída em ruído de
> `NativeCommandError`.

## Rede

Duas armadilhas ao testar com um servidor:

- **`localhost` dentro do emulador é o próprio emulador**, não o host. O host é
  acessível em **`10.0.2.2`**.
- Para expor uma porta do host para o app: `& $adb reverse tcp:8080 tcp:8080`.

## Problemas comuns

| Sintoma | Solução |
|---|---|
| `adb devices` vazio, mas a janela está aberta | `& $adb kill-server` e depois `& $adb devices` |
| `device offline` | Aguardar ~30 s; se persistir, `kill-server` |
| Emulador travado ou tela preta | Fechar a janela; se não fechar, `& $adb emu kill`. Último recurso: iniciar com `-no-snapshot-load` |
| Boot lento ou comportamento estranho acumulado | Iniciar com `-wipe-data` e reinstalar o APK |
| Host sem RAM, tudo engasgando | Fechar aplicativos pesados — o emulador precisa de vários GB |
| `emulator: already running` | Já existe uma instância; usar a janela aberta ou `& $adb emu kill` |
| Boot extremamente lento, sem aceleração | Rodar `-accel-check` (ver acima); com Hyper-V ativo, usar WHPX |

## Referência rápida

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$emu = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
$avd = "OpenTxt_API37"
$apk = "C:\caminho\para\app-debug.apk"
$pkg = "io.github.lucasmm96.opentxt.debug"

& $emu -avd $avd                   # iniciar
& $adb emu kill                    # encerrar (salva snapshot)

& $adb install -r $apk             # instalar / atualizar
& $adb shell pm clear $pkg         # limpar dados
& $adb shell am force-stop $pkg    # matar o processo

& $adb shell screencap -p /sdcard/bug.png ; & $adb pull /sdcard/bug.png .
& $adb logcat -c ; & $adb logcat -b crash -d
```

## Restrições conhecidas

- **RAM fixa em 4 GB** — imposta pela imagem da API 37, não configurável.
- **Sem build no host do emulador (por premissa)** — o guia não instala JDK,
  Gradle, `build-tools` ou `platforms`; o APK vem do ambiente de build
  ([Desenvolvimento](Desenvolvimento), [Build](Build)).
- **`adb` e `emulator` fora do `PATH`** — usar caminho completo.
- **Sem testes instrumentados** — o emulador serve para verificação manual; a
  cobertura automatizada está descrita em [Testes](Testes).
- **Sem hardware virtual** para Bluetooth, NFC, cartão SD, fones e USB.

## Ver também

- [Testes](Testes) — o que é automatizado e o roteiro de verificação manual.
- [Desenvolvimento](Desenvolvimento) — toolchain, JDK 21 e Android SDK.
- [Build](Build) — como gerar o APK que será instalado aqui.
- [Solução de problemas](SolucaoProblemas) — problemas do app, não do emulador.
