$ErrorActionPreference = 'Stop'

Write-Host 'This will delete the PostgreSQL Docker volume and all current data.' -ForegroundColor Yellow
$confirmation = Read-Host 'Type RESET to continue'
if ($confirmation -cne 'RESET') {
    Write-Host 'Cancelled.'
    exit 0
}

docker compose down --volumes --remove-orphans
docker compose up -d postgres

Write-Host 'Waiting for PostgreSQL to become healthy...'
do {
    Start-Sleep -Seconds 2
    $health = docker inspect --format '{{.State.Health.Status}}' core-banking-postgres 2>$null
} while ($health -ne 'healthy')

docker compose up -d --build backend

Write-Host 'Waiting for backend migrations and health check...'
do {
    Start-Sleep -Seconds 3
    try {
        $healthResponse = Invoke-RestMethod -Uri 'http://localhost:8080/actuator/health' -TimeoutSec 3
    } catch {
        $healthResponse = $null
    }
} while ($null -eq $healthResponse -or $healthResponse.status -ne 'UP')

Get-Content '.\backend\src\main\resources\db\seed\base_seed.sql' -Raw |
    docker compose exec -T postgres psql -U banking_app -d core_banking

Get-Content '.\backend\src\main\resources\db\seed\mock_transaction_seed.sql' -Raw |
    docker compose exec -T postgres psql -U banking_app -d core_banking

Write-Host 'Database reset and seed completed successfully.' -ForegroundColor Green
