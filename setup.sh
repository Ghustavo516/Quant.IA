#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_ROOT"

if (( $# > 0 )); then
    echo "Uso: bash setup.sh"
    exit 1
fi

for file in ollama/start.sh ollama/Modelfile; do
    if [[ ! -f "$file" || ! -s "$file" ]]; then
        echo "Erro: $file deve ser um arquivo não vazio. Restaure-o do Git antes de iniciar."
        exit 1
    fi
done

if command -v docker >/dev/null 2>&1 && docker compose version >/dev/null 2>&1; then
    COMPOSE=(docker compose)
elif command -v docker-compose >/dev/null 2>&1; then
    COMPOSE=(docker-compose)
else
    echo "Erro: instale o Docker e o Docker Compose."
    exit 1
fi

if [[ ! -f .env ]]; then
    echo "Erro: copie .env.example para .env e configure as variáveis antes de executar."
    exit 1
fi

COMPOSE+=(--env-file "$PROJECT_ROOT/.env" -f "$PROJECT_ROOT/docker-compose.yml")
"${COMPOSE[@]}" config --quiet
"${COMPOSE[@]}" build core
if ! "${COMPOSE[@]}" up -d core; then
    echo "Erro ao iniciar os serviços. Estado dos contêineres:"
    "${COMPOSE[@]}" ps --all || true
    echo "Últimos logs de Ollama e core:"
    "${COMPOSE[@]}" logs --no-color --tail=100 ollama core || true
    exit 1
fi
