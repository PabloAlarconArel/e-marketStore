#!/bin/sh
set -eu

echo "Creating SNS topics..."

aws sns create-topic \
  --name marketstore-order-events

aws sns create-topic \
  --name marketstore-inventory-events

echo "SNS topics created successfully."