
#!/bin/sh
set -eu

echo "Creating SQS queues..."

aws sqs create-queue \
  --queue-name marketstore-inventory-queue

aws sqs create-queue \
  --queue-name marketstore-order-queue

echo "SQS queues created successfully."