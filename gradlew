#!/usr/bin/env bash
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'
APP_BASE_NAME=`basename "$0"`
MAX_WARN=4
warn () {
    echo "$*"
}
die () {
    echo
    echo "$*"
    echo
    exit 1
}
APP_HOME=`pwd -P`
GRADLE_OPTSArray=()
set -- "$@"
APP_ENV_GRADLE_OPTS=$GRADLE_OPTS
GRADLE_OPTS=$DEFAULT_JVM_OPTS
exec gradle "$@"
