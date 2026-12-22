#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
umask 077
if [[ -n "${JAVA_HOME:-}" ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
if [[ -z "${DEMO_PASSWORT:-}" && ! -f login/data/login.mv.db ]]; then
    read -rs -p "Demopasswort für die drei fiktiven Konten: " DEMO_PASSWORT
    echo
    : "${DEMO_PASSWORT:?Bitte ein Passwort angeben}"
fi
for jar in login/build/libs/Login.jar tickets/build/libs/Tickets.jar portal/build/libs/Portal.jar; do
    [[ -f "$jar" ]] || { echo "Bitte zuerst ./build.sh ausführen." >&2; exit 1; }
done
mkdir -p run
if [[ -f login/data/login.mv.db ]]; then
    for name in idp shared portal tickets idp.jks shared.jks; do
        [[ -s "run/$name" ]] || { echo "run/$name fehlt. Bitte Schlüssel wiederherstellen oder Demo zurücksetzen (README)." >&2; exit 1; }
    done
fi
secret() {
    if [[ ! -s run/$1 ]]; then openssl rand -hex 24 > "run/$1"; fi
    cat "run/$1"
}
idpPass=$(secret idp)
sharedPass=$(secret shared)
portalSecret=$(secret portal)
ticketsSecret=$(secret tickets)
keystore() {
    if [[ ! -f run/$1.jks ]]; then
        KEY_PASS="$2" keytool -genkeypair -alias "$1" -keyalg RSA -keysize 2048 -validity 365 -storetype JKS -keystore "run/$1.jks" -storepass:env KEY_PASS -keypass:env KEY_PASS -dname CN=localhost
    fi
}
keystore idp "$idpPass"
keystore shared "$sharedPass"
root=$PWD
pids=()
stop() {
    for pid in "${pids[@]}"; do kill "$pid" 2>/dev/null || true; done
    wait || true
}
trap stop EXIT
trap 'exit 130' INT TERM
start_app() {
    (
        cd "$1"
        if [[ $1 = login ]]; then
            export IDP_KEYSTORE="$root/run/idp.jks" IDP_KEYSTORE_PASSWORD="$idpPass"
            export DEMO_PASSWORT
            export DEMO_CLIENT_SECRET_PORTAL="$portalSecret" DEMO_CLIENT_SECRET_TICKETS="$ticketsSecret"
        else
            unset DEMO_PASSWORT
            export MEAK_KEYSTORE="$root/run/shared.jks" MEAK_KEYSTORE_PASSWORD="$sharedPass"
            if [[ $1 = portal ]]; then export DEMO_CLIENT_SECRET_PORTAL="$portalSecret"
            else export DEMO_CLIENT_SECRET_TICKETS="$ticketsSecret"; fi
        fi
        exec java -jar "build/libs/$2.jar" "$3"
    ) &
    pid=$!
    pids+=("$pid")
    for i in {1..100}; do
        kill -0 "$pid" || return 1
        if curl --max-time 2 -fs "http://localhost:$3/meak/config" >/dev/null; then return; fi
        sleep 0.2
    done
    echo "$1 startet nicht" >&2
    exit 1
}
start_app login Login 18701
start_app tickets Tickets 18703
start_app portal Portal 18702
echo 'http://localhost:18702/index.html'
while sleep 1; do for pid in "${pids[@]}"; do kill -0 "$pid" || exit 1; done; done
