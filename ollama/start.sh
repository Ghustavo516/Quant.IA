#!/bin/sh
set -eu

mkdir -p "$CUDA_CACHE_PATH"
if [ "$LLM_MODEL" = "quantia-qwen3:fast" ]; then
    export OLLAMA_GO_TEMPLATE=1
fi

ollama serve &
server_pid=$!
trap 'kill "$server_pid" 2>/dev/null || true; wait "$server_pid" || true' INT TERM EXIT

until ollama list >/dev/null 2>&1; do
    if ! kill -0 "$server_pid" 2>/dev/null; then
        wait "$server_pid"
        exit 1
    fi
    sleep 1
done

if [ "$LLM_MODEL" = "quantia-qwen3:fast" ]; then
    base_model=$(awk '$1 == "FROM" { print $2; exit }' /etc/ollama/Modelfile)
    if ! ollama show "$base_model" >/dev/null 2>&1; then
        ollama pull "$base_model"
    fi
    ollama create "$LLM_MODEL" -f /etc/ollama/Modelfile
elif ! ollama show "$LLM_MODEL" >/dev/null 2>&1; then
    ollama pull "$LLM_MODEL"
fi

touch /tmp/ollama-ready
wait "$server_pid"
