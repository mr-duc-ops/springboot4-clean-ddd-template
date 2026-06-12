#!/bin/bash

trivy fs . \
  --scanners vuln \
  --severity HIGH,CRITICAL \
  --exit-code 1 \
  --ignore-unfixed \
  --dependency-tree \
  --no-progress \
  --format table \
  --ignorefile .trivyignore \
  --cache-dir /tmp/trivy-cache