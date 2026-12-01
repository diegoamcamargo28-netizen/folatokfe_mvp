#!/usr/bin/env bash
# Pipeline de CI: Build -> Lint -> Test. Lo ejecutan GitHub Actions y cualquier desarrollador en local.
set -euo pipefail
trap 'c=$?; if [ $c -ne 0 ]; then echo "== RESULTADO: ROJO (el Pull Request no se puede fusionar) =="; fi' EXIT
if command -v javac >/dev/null 2>&1; then JAVAC="javac"; else JAVAC="java -m jdk.compiler/com.sun.tools.javac.Main"; fi

echo "== 1/3 BUILD (javac con todas las advertencias como error) =="
rm -rf out; mkdir -p out
$JAVAC -Xlint:all -Werror -encoding UTF-8 -d out src/*.java test/*.java

echo "== 2/3 LINT (reglas del equipo) =="
if grep -rn "System\.out" src; then echo "LINT: no se permite System.out en src/"; exit 1; fi
if grep -rniE "(password|passwd|secret|token|api[_-]?key)[[:space:]]*[=:][[:space:]]*['\"][^'\"]+['\"]" src test config .github scripts; then
  echo "LINT: posible secreto en texto plano"; exit 1; fi
echo "LINT: sin System.out en src y sin secretos en texto plano"

echo "== 3/3 TEST =="
for t in MvpTest PruebasUnitarias CajaNegraTest; do
  echo "-- $t"; java -Dstdout.encoding=UTF-8 -cp out "$t" | grep -E "^Resumen|FALLA"
  test "${PIPESTATUS[0]}" -eq 0
done
echo "== RESULTADO: VERDE =="
