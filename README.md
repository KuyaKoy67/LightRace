# LightRace

**LightRace** is a physics-based puzzle game written in Java with JavaFX. A laser fires from a red source, and your job is to guide the beam to the green goal. You do this by placing and rotating straight and curved mirrors, and by using water and glass blocks that bend the light. The game is built on real optics: the **law of reflection** and **Snell's law of refraction**.

> Course project for **420-SF3-RE Program Development in a Graphical Environment** (Fall 2026), Prof. Nagat Drawel.

![LightRace gameplay](docs/screenshots/gameplay.png)
<!-- TODO: add a screenshot to docs/screenshots/gameplay.png (a level in progress with the beam drawn) -->

---

## Table of Contents

1. [Features](#features)
2. [Requirements](#requirements)
3. [How to Run](#how-to-run)
4. [How to Play](#how-to-play)
5. [The Physics Behind the Game](#the-physics-behind-the-game)
6. [The 10 Levels](#the-10-levels)
7. [Project Structure](#project-structure)
8. [Running the Tests](#running-the-tests)
9. [Teamwork Summary](#teamwork-summary)
10. [Project Links](#project-links)

---

## Features

- **10 levels** that slowly add new ideas: straight mirrors first, then water and glass, then curved mirrors, and finally a large 900 x 900 "boss" level.
- **Drag-and-drop toolbox** with a counter showing how many pieces of each mirror are left.
- **Accurate beam physics**: mirror reflection, refraction through water (n = 1.33) and glass (n = 1.50), and total internal reflection.
- **Live beam animation** where the light moves more slowly inside water and glass, and a timer shows how long the beam took.
- **Placement checks** that stop you from putting a mirror outside the grid, on top of the laser or the goal, or touching another mirror, a block or a wall.
- **Loop protection**: a beam that bounces more than 50 times is stopped, and the game warns you about a possible loop between mirrors.
- **In-game guide** (the "i" button on the start screen) and a smooth fade between screens.

## Requirements

| Tool | Version |
|------|---------|
| JDK | 22 or newer (we developed with JDK 26) |
| Apache Maven | 3.9 or newer |
| JavaFX | Downloaded automatically by Maven |
| Lombok | Downloaded automatically by Maven |
| JUnit 5 | Downloaded automatically by Maven (tests only) |

An IDE such as **NetBeans** or IntelliJ IDEA is helpful but not required. If you use an IDE, make sure **annotation processing is enabled**, because the project uses Lombok's `@Getter`.

## How to Run

### Option 1: From the command line

```bash
# 1. Clone the repository
git clone https://github.com/KuyaKoy67/LightRace.git
cd LightRace

# 2. Run the game
mvn clean javafx:run
```
<!-- TODO: confirm the exact command matches the plugin in your pom.xml (javafx-maven-plugin). -->

### Option 2: From an IDE (NetBeans / IntelliJ)

1. Open the project folder as a **Maven project**.
2. Let the IDE download the dependencies.
3. Run the class `carl.lightrace.App` (it contains the `main` method).

The window opens at 740 x 640 pixels and cannot be resized.

## How to Play

1. Press **START** on the title screen, then choose a level. (Press the **i** button on the title screen for a short guide.)
2. **Drag** a mirror from the **Tool Box** on the right and drop it on the grid.
3. **Move** a placed mirror by dragging it. **Rotate** it with the **mouse wheel** (5 degrees per notch).
4. **Right-click** a mirror to remove it.
5. **Aim the laser** by clicking or dragging on an empty part of the grid, or by using the **Laser slider** (0 to 360 degrees).
6. Press **PLAY** to fire the beam. If it touches the green goal, you win.
7. Press **NEXT** (or answer "Yes" in the pop-up) to go to the next level. Use **RESET** to remove all your mirrors and start the level again, or **RETURN** to go back to the level select screen.

| Control | What it does |
|---------|--------------|
| Drag from toolbox | Places a new mirror |
| Drag a mirror | Moves it |
| Mouse wheel on a mirror | Rotates it by 5 degrees |
| Right-click a mirror | Removes it |
| Click / drag on empty grid | Aims the laser |
| Laser slider | Sets the laser angle precisely |
| PLAY | Fires the beam |
| RESET | Clears placed mirrors and resets the laser angle |
| RETURN | Back to level select |
| NEXT | Next level (unlocked after you reach the goal) |

**What the status label means:** `Goal!` the beam reached the goal, `Blocked` the beam hit a wall, `Missed` the beam left the grid without touching the goal.

## The Physics Behind the Game

**Law of reflection.** A mirror sends the beam back at the same angle it arrived. In vector form, with beam direction **d** and the mirror's unit normal **n**:

```
r = d - 2 (d . n) n
```

**Snell's law of refraction.** When the beam enters or leaves water or glass, it bends:

```
n1 * sin(theta1) = n2 * sin(theta2)
```

If the beam tries to leave glass or water at too steep an angle, it cannot escape and is reflected instead. This is called **total internal reflection**. The beam also travels at `BEAM_SPEED / n` inside a block, so it is slower in water and glass than in air.

## The 10 Levels

| # | Name | New idea |
|---|------|----------|
| 1 | Straight Shot | One straight mirror |
| 2 | Corner Turn | Two mirrors around a wall |
| 3 | The Preset Obstacle | Zig-zag walls and fixed preset mirrors |
| 4 | The Sunken Basin | A water block bends the beam (no mirrors given) |
| 5 | The Crystal Bridge | A glass block plus one mirror |
| 6 | The Twin-Prism Vault | Water and glass together |
| 7 | The Parabolic Arch | The first curved mirror |
| 8 | The Concave Collector | Curved mirror, straight mirror and water |
| 9 | The Optical Singularity | Everything combined, laser aimed upward |
| 10 | The Grand Prism Fortress | Large 900 x 900 grid, two blocks of each material |

## Project Structure

```
LightRace/
├── pom.xml
├── README.md
├── docs/                          Project report (PDF) and screenshots
└── src/
    ├── main/
    │   ├── java/carl/lightrace/
    │   │   ├── App.java                  Starts the program, switches screens
    │   │   ├── LaunchWindow.java         Title screen controller
    │   │   ├── LevelSelect.java          Level select controller
    │   │   ├── GameController.java       Main game screen: input, drawing, PLAY
    │   │   ├── LevelSystem.java          Builds the 10 levels, tracks the current one
    │   │   ├── Level.java                Data for one level
    │   │   ├── PhysicsEngine.java        Calculates the beam's path
    │   │   ├── BeamAnimator.java         Animates the beam frame by frame
    │   │   ├── PlacementValidator.java   Checks where mirrors may be placed
    │   │   ├── Mirror.java               Abstract base class for mirrors
    │   │   ├── StraightMirror.java       Flat mirror
    │   │   ├── CurvedMirror.java         Arc-shaped mirror
    │   │   ├── ElementBlock.java         Water / glass block (refraction)
    │   │   ├── Obstacle.java             Solid wall
    │   │   └── GameConstants.java        Shared numbers (grid sizes, speed...)
    │   └── resources/
    │       ├── LaunchWindow.fxml
    │       ├── LevelSelectWindow.fxml
    │       ├── GameWindow.fxml
    │       └── styles.css
    └── test/java/carl/lightrace/         JUnit 5 tests
```

For a full description of every class and a class diagram, see the **Project Documentation** PDF in the `docs/` folder.

## Running the Tests

The project has **25 JUnit 5 tests** covering mirror reflection, refraction and total internal reflection, obstacle collisions, the physics engine, placement validation, level data, and the beam animation timing.

```bash
mvn test
```

> The animation test needs the JavaFX toolkit. It skips itself automatically in a headless environment.

## Teamwork Summary

<!-- TODO: edit this table so it matches who really did what. -->

| Team member | Main contributions |
|-------------|--------------------|
| **Roshan Lourdusamy** | Level and LevelSystem (game data and the 10 level designs), PlacementValidator, BeamAnimator (AnimationTimer beam animation), unit tests, and the project documentation (README and report). [add anything else] |
| **Carl Nathan Santos** | Mirror and StraightMirror (reflection), LaunchWindow. [add anything else, for example CurvedMirror, ElementBlock, PhysicsEngine, GameController, FXML screens, CSS] |
| **Benjamin Elli Cunanan** | [add: for example the beam / refraction work, GameController, Trello board management, level testing] |

**How we worked together:** we planned tasks on a Trello board with five columns (Backlog, To Do, In Progress, In Review / Testing, Done) and shared code through a GitHub repository with meaningful commit messages. [Add one or two sentences about how you met, reviewed each other's code, etc.]

## Project Links

- **GitHub repository:** <https://github.com/KuyaKoy67/LightRace>
- **Trello board:** `lightrace-fall-2026`

## Authors

Benjamin Elli Cunanan, Roshan Lourdusamy, Carl Nathan Santos, Vanier College, Fall 2026.
