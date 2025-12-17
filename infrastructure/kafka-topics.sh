#!/bin/bash
kafka-topics --create --topic session-events \
  --partitions 10 --replication-factor 1 \
  --bootstrap-server localhost:9092 \
  --if-not-exists
