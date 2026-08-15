@echo off
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot"
"%USERPROFILE%\apache-maven-3.9.5\bin\mvn.cmd" -f ems\backend\pom.xml clean package -DskipTests
