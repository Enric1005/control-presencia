#!/bin/sh
set -u

api="${API_URL:-http://localhost:8090/api}"
root="${api%/api}"
stamp="$(date +%s)"
email="prueba-$stamp@example.com"
password="$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
changed="$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
employee="empleado-$stamp"
account="{\"email\":\"$email\",\"password\":\"$password\",\"employeeId\":\"$employee\"}"
credentials="{\"email\":\"$email\",\"password\":\"$password\"}"
failures=0

field() {
    sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p"
}

status() {
    curl -s -o /dev/null -w '%{http_code}' "$@"
}

inside() {
    docker compose exec -T nginx curl -s "$@" </dev/null | tr -d '\r'
}

expect() {
    description="$1"
    expected="$2"
    actual="$3"
    if [ "$actual" = "$expected" ]; then
        echo "correcto  $description ($actual)"
    else
        echo "FALLA     $description: se esperaba $expected y llegó $actual"
        failures=$((failures + 1))
    fi
}

cd "$(dirname "$0")/../.." || exit 1

id="$(inside -X POST -d "$account" http://localhost/internal/auth-service/accounts | field id)"
expect "crear una cuenta desde dentro" "true" "$([ -n "$id" ] && echo true || echo false)"
expect "crear cuentas desde fuera" "404" "$(status -X POST -d "$account" "$api/accounts")"
expect "entrar con una contraseña incorrecta" "401" "$(status -X POST -d "{\"email\":\"$email\",\"password\":\"incorrecta\"}" "$api/sessions")"

token="$(curl -s -X POST -d "$credentials" "$api/sessions" | field token)"
expect "entrar con la cuenta" "true" "$([ -n "$token" ] && echo true || echo false)"

expect "ruta protegida sin token" "401" "$(status "$api/schedules")"
expect "ruta protegida con token falso" "401" "$(status -H 'Authorization: Bearer token-falso' "$api/schedules")"
expect "ruta protegida con token válido" "true" "$([ "$(status -H "Authorization: Bearer $token" "$api/schedules")" != 401 ] && echo true || echo false)"
expect "el empleado sale del token" "$employee" "$(inside -D - -H "Authorization: Bearer $token" -H 'X-Employee-Id: empleado-falso' http://localhost/internal/auth-service/verify | sed -n 's/^X-Employee-Id: //p')"
expect "el rol sale del token" "EMPLOYEE" "$(inside -D - -H "Authorization: Bearer $token" -H 'X-Role: MANAGER' http://localhost/internal/auth-service/verify | sed -n 's/^X-Role: //p')"

expect "comprobar tokens desde fuera" "404" "$(status -H "Authorization: Bearer $token" "$api/verify")"
expect "ruta que no existe" "404" "$(status -H "Authorization: Bearer $token" "$api/nada")"
expect "rutas internas desde fuera" "404" "$(status "$root/internal/auth-service/health")"

change="{\"currentPassword\":\"$password\",\"newPassword\":\"$changed\"}"
expect "cambiar la contraseña sin token" "401" "$(status -X PUT -d "$change" "$api/accounts/me/password")"
expect "cambiar la contraseña" "204" "$(status -X PUT -H "Authorization: Bearer $token" -d "$change" "$api/accounts/me/password")"
expect "cambiarla con la actual incorrecta" "400" "$(status -X PUT -H "Authorization: Bearer $token" -d "$change" "$api/accounts/me/password")"
expect "entrar con la contraseña antigua" "401" "$(status -X POST -d "$credentials" "$api/sessions")"
expect "entrar con la contraseña nueva" "201" "$(status -X POST -d "{\"email\":\"$email\",\"password\":\"$changed\"}" "$api/sessions")"

expect "salir" "204" "$(status -X DELETE -H "Authorization: Bearer $token" "$api/sessions/$token")"
expect "un token cerrado ya no vale" "401" "$(status -H "Authorization: Bearer $token" "$api/schedules")"

token="$(curl -s -X POST -d "{\"email\":\"$email\",\"password\":\"$changed\"}" "$api/sessions" | field token)"
expect "cerrar una cuenta desde fuera" "404" "$(status -X POST -H "Authorization: Bearer $token" "$api/accounts/$id/closing")"
expect "cerrar una cuenta desde dentro" "204" "$(inside -o /dev/null -w '%{http_code}' -X POST "http://localhost/internal/auth-service/accounts/$id/closing")"
expect "la sesión de una cuenta cerrada ya no vale" "401" "$(status -H "Authorization: Bearer $token" "$api/schedules")"
expect "entrar con una cuenta cerrada" "401" "$(status -X POST -d "{\"email\":\"$email\",\"password\":\"$changed\"}" "$api/sessions")"

if [ "$failures" -gt 0 ]; then
    echo "$failures comprobaciones fallidas"
    exit 1
fi
echo "Todas las comprobaciones correctas"
