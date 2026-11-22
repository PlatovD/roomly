#!/bin/sh
set -eu

exec java ${JAVA_OPTS:-} -cp "/app/lib/*" io.github.platovd.roomly.Main "$@"
