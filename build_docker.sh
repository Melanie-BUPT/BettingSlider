#!/bin/bash
NAMESPACE="${1:-codebase_b1370_app}"
docker build -t "$NAMESPACE" .