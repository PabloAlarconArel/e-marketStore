

#!/bin/bash
set -euo pipefail

export AWS_DEFAULT_REGION=us-east-1
export AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID:-test}"
export AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY:-test}"

API_NAME="marketstore-api"

log() {
    echo "[API-GATEWAY] $1" >&2
}

if ! command -v aws >/dev/null 2>&1; then
    log "ERROR: AWS CLI no está disponible."
    exit 1
fi

API_ID=$(aws apigatewayv2 get-apis \
    --query "Items[?Name=='$API_NAME'].ApiId | [0]" \
    --output text)

if [[ -z "$API_ID" || "$API_ID" == "None" ]]; then
    log "Creando HTTP API..."

    API_ID=$(aws apigatewayv2 create-api \
        --name "$API_NAME" \
        --protocol-type HTTP \
        --query "ApiId" \
        --output text)
else
    log "API existente: $API_ID"
fi

log "API_ID: $API_ID"

ensure_integration() {
    local uri="$1"
    local integration_id

    integration_id=$(aws apigatewayv2 get-integrations \
        --api-id "$API_ID" \
        --query "Items[?IntegrationUri=='$uri'].IntegrationId | [0]" \
        --output text)

    if [[ -z "$integration_id" || "$integration_id" == "None" ]]; then
        log "Creando integración: $uri"

        integration_id=$(aws apigatewayv2 create-integration \
            --api-id "$API_ID" \
            --integration-type HTTP_PROXY \
            --integration-method ANY \
            --integration-uri "$uri" \
            --payload-format-version 1.0 \
            --query "IntegrationId" \
            --output text)
    else
        log "Integración existente: $integration_id"
    fi

    printf '%s' "$integration_id"
}


AUTH_BASE=$(ensure_integration \
    "http://marketstore-auth:8080/api/auth")

AUTH_PROXY=$(ensure_integration \
    "http://marketstore-auth:8080/api/auth/{proxy}")


PRODUCT_BASE=$(ensure_integration \
    "http://marketstore-product:8082/api/products")

PRODUCT_PROXY=$(ensure_integration \
    "http://marketstore-product:8082/api/products/{proxy}")


ORDER_BASE=$(ensure_integration \
    "http://marketstore-order:8081/api/orders")

ORDER_PROXY=$(ensure_integration \
    "http://marketstore-order:8081/api/orders/{proxy}")


INVENTORY_BASE=$(ensure_integration \
    "http://marketstore-inventory:8083/api/inventory")

INVENTORY_PROXY=$(ensure_integration \
    "http://marketstore-inventory:8083/api/inventory/{proxy}")


ensure_route() {
    local route_key="$1"
    local integration_id="$2"
    local route_id

    route_id=$(aws apigatewayv2 get-routes \
        --api-id "$API_ID" \
        --query "Items[?RouteKey=='$route_key'].RouteId | [0]" \
        --output text)

    if [[ -z "$route_id" || "$route_id" == "None" ]]; then
        log "Creando ruta: $route_key"

        aws apigatewayv2 create-route \
            --api-id "$API_ID" \
            --route-key "$route_key" \
            --target "integrations/$integration_id" \
            >/dev/null
    else
        log "Ruta existente: $route_key"
    fi
}


ensure_route "ANY /api/auth" "$AUTH_BASE"
ensure_route "ANY /api/auth/{proxy+}" "$AUTH_PROXY"


ensure_route "ANY /api/products" "$PRODUCT_BASE"
ensure_route "ANY /api/products/{proxy+}" "$PRODUCT_PROXY"


ensure_route "ANY /api/orders" "$ORDER_BASE"
ensure_route "ANY /api/orders/{proxy+}" "$ORDER_PROXY"


ensure_route "ANY /api/inventory" "$INVENTORY_BASE"
ensure_route "ANY /api/inventory/{proxy+}" "$INVENTORY_PROXY"


STAGE=$(aws apigatewayv2 get-stages \
    --api-id "$API_ID" \
    --query "Items[?StageName=='\$default'].StageName | [0]" \
    --output text)

if [[ -z "$STAGE" || "$STAGE" == "None" ]]; then
    log "Creando stage \$default..."

    aws apigatewayv2 create-stage \
        --api-id "$API_ID" \
        --stage-name '$default' \
        --auto-deploy \
        >/dev/null
else
    log "Stage existente: $STAGE"
fi

log "API Gateway configurado correctamente."

echo "API ID: $API_ID"
echo "Endpoint local:"
echo "http://${API_ID}.execute-api.localhost.floci.io:4566"
