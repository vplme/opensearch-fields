#!/usr/bin/env bash
set -euo pipefail

OPENSEARCH_URL="${OPENSEARCH_URL:-http://localhost:9200}"
INDEX="movies"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DATA_FILE="$SCRIPT_DIR/../data/movies.ndjson"

# ── 1. Check OpenSearch is reachable ─────────────────────────────────────────
echo "Checking OpenSearch at $OPENSEARCH_URL ..."
if ! curl -sf "$OPENSEARCH_URL" > /dev/null; then
  echo "ERROR: OpenSearch is not reachable at $OPENSEARCH_URL"
  echo "Start the stack with: docker compose up -d"
  exit 1
fi
echo "OpenSearch is up."

# ── 2. Delete index if it exists (idempotent re-runs) ────────────────────────
echo "Deleting index '$INDEX' if it exists ..."
curl -sf -X DELETE "$OPENSEARCH_URL/$INDEX" > /dev/null || true

# ── 3. Create index with explicit mapping ─────────────────────────────────────
echo "Creating index '$INDEX' with explicit mapping ..."
curl -sf -X PUT "$OPENSEARCH_URL/$INDEX" \
  -H 'Content-Type: application/json' \
  -d '{
    "settings": {
      "number_of_shards": 1,
      "number_of_replicas": 0
    },
    "mappings": {
      "properties": {
        "title":            { "type": "text" },
        "year":             { "type": "integer" },
        "genres":           { "type": "keyword" },
        "director":         { "type": "keyword" },
        "cast":             { "type": "keyword" },
        "rating":           { "type": "float" },
        "votes":            { "type": "integer" },
        "duration_minutes": { "type": "integer" },
        "language":         { "type": "keyword" },
        "description":      { "type": "text" }
      }
    }
  }' | grep -q '"acknowledged":true' || { echo "ERROR: Failed to create index"; exit 1; }
echo "Index created."

# ── 4. Bulk load data ─────────────────────────────────────────────────────────
echo "Loading data from $DATA_FILE ..."
BULK_RESPONSE=$(curl -sf -X POST "$OPENSEARCH_URL/_bulk" \
  -H 'Content-Type: application/x-ndjson' \
  --data-binary "@$DATA_FILE")

if echo "$BULK_RESPONSE" | grep -q '"errors":true'; then
  echo "WARNING: Bulk load completed with errors:"
  echo "$BULK_RESPONSE" | grep '"error"' | head -5
else
  echo "Bulk load succeeded."
fi

# ── 5. Confirm doc count ──────────────────────────────────────────────────────
echo "Refreshing index ..."
curl -sf -X POST "$OPENSEARCH_URL/$INDEX/_refresh" > /dev/null

COUNT=$(curl -sf "$OPENSEARCH_URL/$INDEX/_count" | grep -o '"count":[0-9]*' | grep -o '[0-9]*')
echo "Done. Documents in '$INDEX': $COUNT"
