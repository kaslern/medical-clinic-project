#!/bin/bash

URL="http://localhost:8080/visits"

BODY='{
    "startTime": "2031-04-10T09:00:00",
    "endTime": "2031-04-10T09:30:00",
    "doctorId": "2c0c6e43-d394-46e4-9938-5ff6315728dc"
}'

curl -sS -w '\nRequest A: HTTP %{http_code}\n' \
  -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d "$BODY" &

curl -sS -w '\nRequest B: HTTP %{http_code}\n' \
  -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d "$BODY" &

wait
