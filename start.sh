#!/bin/sh
appUrl='http://localhost:8090'
databaseVolume='control-presencia_mysql-data'
services='auth-service schedule-service'
maxAttempts=60
secondsBetweenAttempts=2
dockerNeeded='Para usar la aplicación necesitas Docker Desktop instalado y abierto. Ábrelo, espera a que arranque y vuelve a intentarlo.'
somethingFailed='Ha ocurrido un error al iniciar la aplicación. Vuelve a intentarlo dentro de un momento.'

startApplication() {
    assertDockerIsReady
    echo 'Iniciando la aplicación. Puede tardar unos minutos...'
    [ -f .env ] || createPasswords
    startContainers
    for service in $services; do waitForService "$service"; done
    echo "La aplicación está lista en $appUrl"
}

assertDockerIsReady() {
    command -v docker >/dev/null 2>&1 || stopWithMessage "$dockerNeeded"
    docker info >/dev/null 2>&1 || stopWithMessage "$dockerNeeded"
}

createPasswords() {
    docker volume inspect "$databaseVolume" >/dev/null 2>&1 && stopWithMessage "$somethingFailed"
    while read -r line; do echo "$line$(randomPassword)"; done < .env.example > .env
}

randomPassword() {
    od -An -N16 -tx1 /dev/urandom | tr -d ' \n'
}

startContainers() {
    docker compose up --build -d >/dev/null 2>&1 || stopWithMessage "$somethingFailed"
    docker compose restart nginx >/dev/null 2>&1 || stopWithMessage "$somethingFailed"
}

waitForService() {
    attempt=0
    until isReady "$1"; do
        attempt=$((attempt + 1))
        [ "$attempt" -lt "$maxAttempts" ] || stopWithMessage "$somethingFailed"
        sleep "$secondsBetweenAttempts"
    done
}

isReady() {
    docker compose exec -T nginx curl -sf "http://localhost/internal/$1/health" </dev/null >/dev/null 2>&1
}

stopWithMessage() {
    printf '\n%s\n' "$1" >&2
    exit 1
}

cd "$(dirname "$0")" || exit 1
startApplication
