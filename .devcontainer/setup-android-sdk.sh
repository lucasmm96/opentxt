#!/usr/bin/env bash
#
# Provisiona o Android SDK mínimo exigido pelo projeto OpenTxt.
#
# Roda automaticamente no onCreateCommand do dev container (ver
# devcontainer.json), isto é, a cada criação ou rebuild do Codespace. Também
# pode ser executado à mão:
#
#     bash .devcontainer/setup-android-sdk.sh
#
# O script é idempotente: componentes já instalados são pulados, então
# reexecutá-lo não baixa nem reinstala nada.
#
# Componentes instalados — e nada além deles. O projeto não usa NDK, CMake,
# emulador nem system images:
#
#   cmdline-tools;latest      fornece o próprio sdkmanager (revisão 240)
#   platforms;android-37.2    compileSdk 37 + compileSdkMinor 2
#   build-tools;36.0.0        mínimo e padrão do AGP 9.5
#   platform-tools            adb, usado por `./gradlew installDebug`
#
# O JDK 21 vem da feature `java` do dev container. Este script apenas confirma
# que ele é o JDK ativo e, se o SDKMAN da imagem estiver apontando para outro
# JDK, reaponta o symlink `current` para o JDK 21 já instalado.

set -euo pipefail

# --- configuração -----------------------------------------------------------

# Pacote oficial do cmdline-tools, obtido de
# https://dl.google.com/android/repository/repository2-3.xml (revisão 240).
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-17093898_latest.zip"

REQUIRED_PACKAGES=(
  "platform-tools"
  "platforms;android-37.2"
  "build-tools;36.0.0"
)

JAVA_MAJOR_REQUIRED=21

# O dev container exporta ANDROID_HOME; fora dele, o padrão é $HOME/android-sdk.
SDK_ROOT="${ANDROID_HOME:-$HOME/android-sdk}"
SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"

# --- utilidades -------------------------------------------------------------

log() { printf '[setup-android-sdk] %s\n' "$*"; }

die() {
  printf '[setup-android-sdk] ERRO: %s\n' "$*" >&2
  exit 1
}

# --- 1. JDK 21 --------------------------------------------------------------

java_major() {
  java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p'
}

ensure_jdk21() {
  command -v java >/dev/null 2>&1 || die "java não encontrado no PATH."

  if [ "$(java_major)" = "$JAVA_MAJOR_REQUIRED" ]; then
    log "JDK: $(java -version 2>&1 | head -1)"
    return 0
  fi

  # A imagem universal traz vários JDKs no SDKMAN e o default pode não ser o 21.
  # Repontar o symlink `current` é exatamente o que `sdk default java` faz, sem
  # depender do CLI nem de nomes de candidatos.
  local candidates=/usr/local/sdkman/candidates/java
  if [ -d "$candidates" ] && [ -w "$candidates" ]; then
    local jdk21
    jdk21="$(find "$candidates" -maxdepth 1 -mindepth 1 -type d -name '21.*' | sort -V | tail -1)"
    if [ -n "$jdk21" ] && [ -x "$jdk21/bin/java" ]; then
      log "JDK ativo era '$(java -version 2>&1 | head -1)'; apontando para $(basename "$jdk21")"
      ln -sfn "$jdk21" "$candidates/current"
      hash -r
    fi
  fi

  if [ "$(java_major)" != "$JAVA_MAJOR_REQUIRED" ]; then
    die "JDK $JAVA_MAJOR_REQUIRED é obrigatório (AGP 9.5 + Kotlin 2.3.21), mas o java ativo é '$(java -version 2>&1 | head -1)'. Instale um JDK $JAVA_MAJOR_REQUIRED e aponte JAVA_HOME para ele."
  fi

  log "JDK: $(java -version 2>&1 | head -1)"
}

# --- 2. cmdline-tools -------------------------------------------------------

install_cmdline_tools() {
  if [ -x "$SDKMANAGER" ]; then
    log "cmdline-tools: já instalado"
    return 0
  fi

  log "cmdline-tools: instalando em $SDK_ROOT"
  local tmp
  tmp="$(mktemp -d)" || die "não foi possível criar um diretório temporário"

  if ! curl -fsSL --retry 3 --retry-delay 2 -o "$tmp/cmdline-tools.zip" "$CMDLINE_TOOLS_URL"; then
    rm -rf "$tmp"
    die "falha ao baixar $CMDLINE_TOOLS_URL"
  fi

  if ! unzip -q "$tmp/cmdline-tools.zip" -d "$tmp"; then
    rm -rf "$tmp"
    die "falha ao descompactar o cmdline-tools (unzip disponível?)"
  fi

  # O pacote vem como cmdline-tools/ e o sdkmanager exige o layout
  # <sdk>/cmdline-tools/latest/.
  mkdir -p "$SDK_ROOT/cmdline-tools"
  rm -rf "$SDK_ROOT/cmdline-tools/latest"
  if ! mv "$tmp/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"; then
    rm -rf "$tmp"
    die "falha ao mover o cmdline-tools para $SDK_ROOT"
  fi

  rm -rf "$tmp"
  [ -x "$SDKMANAGER" ] || die "sdkmanager não encontrado em $SDKMANAGER após a instalação"
}

# --- 3. licenças ------------------------------------------------------------

accept_licenses() {
  log "aceitando as licenças do SDK"

  # `yes` morre com SIGPIPE quando o sdkmanager fecha o stdin, o que faria
  # `set -o pipefail` abortar o script. O pipefail fica desligado apenas nesta
  # pipeline e o status considerado é o do próprio sdkmanager.
  local rc
  set +o pipefail
  yes | "$SDKMANAGER" --sdk_root="$SDK_ROOT" --licenses > /dev/null 2>&1
  rc=${PIPESTATUS[1]}
  set -o pipefail

  [ "$rc" -eq 0 ] || die "sdkmanager --licenses falhou (código $rc)"
}

# --- 4. componentes ---------------------------------------------------------

# Um pacote está instalado quando o sdkmanager já escreveu o package.xml dele
# ("platforms;android-37.2" -> $SDK_ROOT/platforms/android-37.2). A checagem é
# feita no disco, e não na saída de `sdkmanager --list_installed`, porque esse
# formato de tabela muda entre revisões do cmdline-tools.
is_installed() {
  local dir="$SDK_ROOT/${1//;/\/}"
  [ -f "$dir/package.xml" ]
}

install_packages() {
  local pkg
  for pkg in "${REQUIRED_PACKAGES[@]}"; do
    if is_installed "$pkg"; then
      log "$pkg: já instalado"
      continue
    fi
    log "$pkg: instalando"
    "$SDKMANAGER" --sdk_root="$SDK_ROOT" "$pkg" > /dev/null \
      || die "falha ao instalar $pkg"
  done
}

verify_packages() {
  local pkg missing=()
  for pkg in "${REQUIRED_PACKAGES[@]}"; do
    if ! is_installed "$pkg"; then
      missing+=("$pkg")
    fi
  done

  if [ "${#missing[@]}" -ne 0 ]; then
    die "componentes ausentes após a instalação: ${missing[*]}"
  fi
}

# --- main -------------------------------------------------------------------

main() {
  log "SDK de destino: $SDK_ROOT"
  ensure_jdk21
  install_cmdline_tools
  accept_licenses
  install_packages
  verify_packages
  log "Android SDK pronto em $SDK_ROOT"
}

main "$@"
