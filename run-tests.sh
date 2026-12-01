#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out/classes
javac -d out/classes src/*/*.java tests/*.java
java -cp out/classes ParkingPatternsTest
java -cp out/classes StructuralPatternsTest
java -cp out/classes BehavioralPatternsTest
