#!/bin/bash

URL="http://localhost:8080/visits/3/book"

curl -sS -w '\nPatient A: HTTP %{http_code}\n' \
  -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d '{"patientId":"1a5d0ba2-862e-4856-8583-067168892213"}' &

curl -sS -w '\nPatient B: HTTP %{http_code}\n' \
  -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d '{"patientId":"45a14173-de8d-4d61-8d70-393dc5b3a133"}' &

wait
