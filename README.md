# Connect Four

Two players share one computer. Red goes first. Drop discs into a 7 × 6 board and connect four horizontally, vertically or diagonally to win. A full board without a winner is a draw.

## Get the project

Install a JDK (version 11 or later) and Git. Swing comes with the JDK.
Check that both `java -version` and `javac -version` report version 11 or newer.
With access to this private repository, run the following commands.

```sh
git clone https://github.com/kp395/BoardGame.git
cd BoardGame
```

If you already have the source, open a terminal in the folder containing `src` and `test`.

## Run from a terminal

On macOS or Linux, run these commands from the project folder.

```sh
javac --release 11 -d build/classes src/*.java src/Service/*.java
java -cp build/classes Main
```

The game opens in a desktop window. For future sessions, repeat the second command. Recompile after changing the source.

## Run in IntelliJ IDEA

1. Choose **File → Open** and select the BoardGame folder.
2. In **File → Project Structure → Project**, select a JDK of version 11 or later.
3. If needed, right-click `src` and select **Mark Directory as → Sources Root**.
4. Open `src/Main.java` and click the green run icon beside `main`.

## Controls

| Action | Mouse | Keyboard |
| --- | --- | --- |
| Drop a disc | Click a column | 1–7 |
| Take back the last move | Undo | U |
| Start a new game | Restart or Play again | R |

A full column leaves the current turn unchanged. Winning discs are marked with rings.

## Run the tests

Compile the game using the first terminal command under **Run from a terminal**, then run the following from the project folder.

```sh
javac --release 11 -cp build/classes -d build/classes test/GameTest.java
java -Djava.awt.headless=true -cp build/classes GameTest
```

A successful run prints `All game and UI checks passed`. The tests run without opening a window.
