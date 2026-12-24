#!/bin/bash
# Dev client on virtual display :97, straight into runClient/saves/testlab. Usage: client_run.sh <log> <max seconds>
cd ~/cobblemon-26.4
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 LIBGL_ALWAYS_SOFTWARE=1 JAVA_TOOL_OPTIONS="-Dfabric.debug.disableModIds=modmenu"
timeout "$2" xvfb-run -n 97 -s "-screen 0 1280x720x24" ./gradlew runClient --args="--quickPlaySingleplayer testlab --username=AshKetchum" > "$1" 2>&1; echo "exit $?" >> "$1"
