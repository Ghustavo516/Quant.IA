#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

GPU=true
case "${1:-}" in
    --cpu) GPU=false ;;
    ""|--gpu) ;;
    *) echo "Uso: bash docker/setup.sh [--gpu|--cpu]"; exit 1 ;;
esac
if (( $# > 1 )); then
    echo "Uso: bash docker/setup.sh [--gpu|--cpu]"
    exit 1
fi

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

COMPOSE+=(--env-file "$PROJECT_ROOT/.env" -f "$PROJECT_ROOT/docker/docker-compose.yml")
if [[ "$GPU" == true ]]; then
    COMPOSE+=(-f "$PROJECT_ROOT/docker/docker-compose.gpu.yml")
fi
"${COMPOSE[@]}" config --quiet
"${COMPOSE[@]}" build core
"${COMPOSE[@]}" up -d mysql ollama

# Aguarda o servidor Ollama antes do download inicial do modelo.
for ((tentativa = 1; tentativa <= 30; tentativa++)); do
    if "${COMPOSE[@]}" exec -T ollama ollama list >/dev/null 2>&1; then
        break
    fi
    if (( tentativa == 30 )); then
        echo "Erro: Ollama não ficou disponível. Verifique os logs do serviço."
        exit 1
    fi
    sleep 2
done

# O Compose resolve o modelo do .env, incluindo o padrão e as variáveis do terminal.
MODEL="$("${COMPOSE[@]}" run --rm -T --no-deps --entrypoint printenv core LLM_MODEL)"
if [[ -z "$MODEL" ]]; then
    echo "Erro: LLM_MODEL não foi resolvido pelo Compose."
    exit 1
fi
"${COMPOSE[@]}" exec -T ollama ollama pull "$MODEL"
"${COMPOSE[@]}" up -d core
