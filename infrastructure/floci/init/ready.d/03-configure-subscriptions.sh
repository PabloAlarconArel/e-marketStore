
#!/bin/sh
set -eu

echo "Configuring SNS and SQS subscriptions..."

REGION="us-east-1"
ACCOUNT_ID="000000000000"

ORDER_TOPIC_ARN=$(aws sns list-topics \
  --query "Topics[?contains(TopicArn, 'marketstore-order-events')].TopicArn | [0]" \
  --output text)

INVENTORY_TOPIC_ARN=$(aws sns list-topics \
  --query "Topics[?contains(TopicArn, 'marketstore-inventory-events')].TopicArn | [0]" \
  --output text)


INVENTORY_QUEUE_URL=$(aws sqs get-queue-url \
  --queue-name marketstore-inventory-queue \
  --query QueueUrl \
  --output text)

ORDER_QUEUE_URL=$(aws sqs get-queue-url \
  --queue-name marketstore-order-queue \
  --query QueueUrl \
  --output text)


INVENTORY_QUEUE_ARN=$(aws sqs get-queue-attributes \
  --queue-url "$INVENTORY_QUEUE_URL" \
  --attribute-names QueueArn \
  --query Attributes.QueueArn \
  --output text)

ORDER_QUEUE_ARN=$(aws sqs get-queue-attributes \
  --queue-url "$ORDER_QUEUE_URL" \
  --attribute-names QueueArn \
  --query Attributes.QueueArn \
  --output text)

python3 - "$ORDER_TOPIC_ARN" "$INVENTORY_QUEUE_ARN" \
  "$INVENTORY_TOPIC_ARN" "$ORDER_QUEUE_ARN" <<'PY'

import json
import sys

order_topic, inventory_queue, inventory_topic, order_queue = sys.argv[1:]

def create_policy(topic_arn, queue_arn):
    return {
        "Version": "2012-10-17",
        "Statement": [{
            "Sid": "AllowSNS",
            "Effect": "Allow",
            "Principal": {"Service": "sns.amazonaws.com"},
            "Action": "sqs:SendMessage",
            "Resource": queue_arn,
            "Condition": {
                "ArnEquals": {
                    "aws:SourceArn": topic_arn
                }
            }
        }]
    }

with open("/tmp/inventory-policy.json", "w") as f:
    json.dump({"Policy": json.dumps(
        create_policy(order_topic, inventory_queue)
    )}, f)

with open("/tmp/order-policy.json", "w") as f:
    json.dump({"Policy": json.dumps(
        create_policy(inventory_topic, order_queue)
    )}, f)

PY

aws sqs set-queue-attributes \
  --queue-url "$INVENTORY_QUEUE_URL" \
  --attributes file:///tmp/inventory-policy.json

aws sqs set-queue-attributes \
  --queue-url "$ORDER_QUEUE_URL" \
  --attributes file:///tmp/order-policy.json

aws sns subscribe \
  --topic-arn "$ORDER_TOPIC_ARN" \
  --protocol sqs \
  --notification-endpoint "$INVENTORY_QUEUE_ARN" \
  --attributes RawMessageDelivery=true

aws sns subscribe \
  --topic-arn "$INVENTORY_TOPIC_ARN" \
  --protocol sqs \
  --notification-endpoint "$ORDER_QUEUE_ARN" \
  --attributes RawMessageDelivery=true

echo "SNS subscriptions configurado exitosamente."
