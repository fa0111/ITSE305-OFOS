# OFOS — UC-04: Add to Cart (ITSE403)

Author and tester: Yaseen Mohamed Mesbah

## Run on Windows (Command Prompt, inside this folder)

```
mkdir out
dir /s /b src\*.java test\*.java > sources.txt
javac -encoding UTF-8 -cp lib\junit-platform-console-standalone-1.10.0.jar -d out @sources.txt
java -cp out Main
java -jar lib\junit-platform-console-standalone-1.10.0.jar -cp out --scan-classpath --details-theme=ascii
```

## Run on macOS / Linux

```
mkdir -p out
javac -encoding UTF-8 -cp lib/junit-platform-console-standalone-1.10.0.jar -d out $(find src test -name "*.java")
java -cp out Main
java -jar lib/junit-platform-console-standalone-1.10.0.jar -cp out --scan-classpath --details-theme=ascii
```

`java -cp out Main -i` starts the interactive cart menu.

Expected result: 69 tests found, 69 successful, 0 failed.
