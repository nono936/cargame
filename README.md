# Claw Racing

LibGDX desktop racing game.

## Requirements

- JDK 17 or newer

## Run

    ./gradlew run

Or:

    ./scripts/run.sh

The game opens a desktop window, so it needs a local graphical session.
Headless servers without a display will compile successfully but cannot launch GLFW.

## Build

    ./gradlew build

Executable distribution archives are generated under `build/distributions/`.

## Controls

- W / S: accelerate and brake/reverse
- A / D: steer
- Enter: start from the main menu
- Esc: pause/resume

## Features

- 1280x720 LibGDX desktop window
- Generated racing car texture
- WASD driving controls
- Camera follows the car
- FPS display
- Main menu
- ESC pause overlay
