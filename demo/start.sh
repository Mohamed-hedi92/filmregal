#!/bin/bash
set -euo pipefail

# Kein Passwort nötig: MongoDB ist nur innerhalb des Containers erreichbar.
# Der kleine Cache passt zum kostenlosen Server mit 512 MB Arbeitsspeicher.
mongod --bind_ip 127.0.0.1 --wiredTigerCacheSizeGB 0.25 --quiet \
    --setParameter diagnosticDataCollectionEnabled=false > /dev/null &

for _ in {1..240}; do
    (: < /dev/tcp/127.0.0.1/27017) 2> /dev/null && break
    sleep 0.5
done

MONGO_URI=mongodb://127.0.0.1:27017 \
    /opt/java/bin/java -Xmx128m -XX:+UseSerialGC -XX:MaxMetaspaceSize=128m -jar /app/quarkus-run.jar &

# Fällt einer der beiden Dienste aus, endet der Container und Render startet ihn neu.
wait -n || true
exit 1
