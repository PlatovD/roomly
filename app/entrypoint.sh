#!/bin/sh
set -eu

exec java -Djava.net.preferIPv4Stack=true ${JAVA_OPTS:-} -cp "/app/lib/*" io.github.platovd.roomly.Main "$@"
