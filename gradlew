#!/bin/sh
# Minimal Gradle wrapper launcher (requires gradle/wrapper/gradle-wrapper.jar generated via 'gradle wrapper')
APP_HOME=$(cd "$(dirname "$0")" && pwd -P)
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
if [ ! -f "$CLASSPATH" ]; then
  echo "gradle-wrapper.jar not found. Run: gradle wrapper --gradle-version 9.6.0" >&2
  exit 1
fi
exec java -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
