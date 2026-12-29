#!/bin/sh
set -eu

echo "[ollama] Iniciando servidor para preparar o modelo $LLM_MODEL."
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
        echo "[ollama] Baixando modelo base $base_model."
        ollama pull "$base_model"
    fi
    echo "[ollama] Aplicando Modelfile ao modelo $LLM_MODEL."
    ollama create "$LLM_MODEL" -f /etc/ollama/Modelfile
elif ! ollama show "$LLM_MODEL" >/dev/null 2>&1; then
    echo "[ollama] Baixando modelo $LLM_MODEL."
    ollama pull "$LLM_MODEL"
fi

touch /tmp/ollama-ready
echo "[ollama] Modelo $LLM_MODEL pronto."
wait "$server_pid"
