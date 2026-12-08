#!/bin/sh
# Scripted DEMO tour; shown on screen
cd "$(dirname "$0")"
[ -f dist/clientnest-crm.jar ] || ./build.sh || exit 1
printf '1\nadmin\nadmin123\n4\n\n5\n1\n6\nlicense\n1\nAli Valiyev\n+998901234567\nTashkent, Yunusobod 5\nB\n1,3\n2026-11-20 10:00\n1\n3000\nali12345\n4\nAli\n7\n0\n2\n1\nliwei123\n1\n2\n3\n0\n3\n7\nali12345\n1\n2\n0\n3\n2\ndilnoza123\n3\n2\nPlease add Uzbek language.\n0\n0\n' | java -jar dist/clientnest-crm.jar --console --demo
