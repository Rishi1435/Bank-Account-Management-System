#!/bin/bash

# Trigger event replay for the current account view projection
PROJECTION_NAME="account-views"

echo "Triggering replay for projection: $PROJECTION_NAME"

curl -X POST "http://localhost:8080/api/admin/replay?projectionName=$PROJECTION_NAME"

echo -e "\nReplay requested. Check application logs for progress."
