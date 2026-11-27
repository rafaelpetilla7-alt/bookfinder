#!/bin/sh
# Starts BookFinder. Needs Java 17 or newer (see README-RUN.txt).
cd "$(dirname "$0")/app" || exit 1
exec java -jar BookFinder.jar "$@"
