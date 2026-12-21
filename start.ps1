$appUrl = 'http://localhost:8090'
$databaseVolume = 'control-presencia_mysql-data'
$services = 'auth-service', 'schedule-service'
$maxAttempts = 60
$secondsBetweenAttempts = 2
$dockerNeeded = 'Para usar la aplicación necesitas Docker Desktop instalado y abierto. Ábrelo, espera a que arranque y vuelve a intentarlo.'
$somethingFailed = 'Ha ocurrido un error al iniciar la aplicación. Vuelve a intentarlo dentro de un momento.'

function Start-Application {
    Assert-DockerIsReady
    Write-Host 'Iniciando la aplicación. Puede tardar unos minutos...'
    if (-not (Test-Path '.env')) { New-Passwords }
    Start-Containers
    foreach ($service in $services) { Wait-ForService $service }
    Write-Host "La aplicación está lista en $appUrl"
}

function Assert-DockerIsReady {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { Stop-WithMessage $dockerNeeded }
    if (-not (Test-Command 'docker info')) { Stop-WithMessage $dockerNeeded }
}

function New-Passwords {
    if (Test-Command "docker volume inspect $databaseVolume") { Stop-WithMessage $somethingFailed }
    $lines = Get-Content '.env.example' | ForEach-Object { $_ + [guid]::NewGuid().ToString('N') }
    Set-Content '.env' $lines -Encoding Ascii
}

function Start-Containers {
    if (-not (Test-Command 'docker compose up --build -d')) { Stop-WithMessage $somethingFailed }
    if (-not (Test-Command 'docker compose restart nginx')) { Stop-WithMessage $somethingFailed }
}

function Wait-ForService($service) {
    foreach ($attempt in 1..$maxAttempts) {
        if (Test-Service $service) { return }
        Start-Sleep -Seconds $secondsBetweenAttempts
    }
    Stop-WithMessage $somethingFailed
}

function Test-Service($service) {
    return Test-Command "docker compose exec -T nginx curl -sf http://localhost/internal/$service/health"
}

function Test-Command($command) {
    cmd /c "$command >nul 2>&1"
    return $LASTEXITCODE -eq 0
}

function Stop-WithMessage($message) {
    Write-Host "`n$message" -ForegroundColor Red
    exit 1
}

Set-Location $PSScriptRoot
Start-Application
