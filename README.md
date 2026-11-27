# Simple Calculator

A desktop calculator built with **Java Swing** that supports basic arithmetic, a few scientific functions, keyboard input, calculation history and a dark mode. The project is designed to demonstrate **event handling in Java** using an **Event Manager** class and several **event listeners**.

> B.Tech Mini Project | Language: Java | GUI Toolkit: Swing / AWT

---

## Table of Contents
1. [Features](#features)
2. [Technologies Used](#technologies-used)
3. [Project Structure](#project-structure)
4. [How to Run](#how-to-run)
5. [How to Use](#how-to-use)
6. [Keyboard Shortcuts](#keyboard-shortcuts)
7. [Event Handling Concept](#event-handling-concept)
8. [How the Calculator Works](#how-the-calculator-works)
9. [Swing Components Used](#swing-components-used)
10. [Screenshots](#screenshots)
11. [Future Enhancements](#future-enhancements)
12. [Author](#author)

---

## Features

- Basic operations: addition, subtraction, multiplication, division
- Chained calculations, for example `5 + 3 + 2`
- Extra functions: percentage (`%`), square root (`√`), square (`x²`), reciprocal (`1/x`), sign change (`±`)
- Backspace, `C` (clear all) and `CE` (clear current entry)
- Error handling for divide by zero and square root of a negative number
- Clean results without floating-point noise (`0.1 + 0.2` shows `0.3`)
- **History panel** that records every calculation, with a Clear History button
- **Dark mode** toggle
- Full **keyboard support**
- Hover colour effect on buttons
- Confirmation dialog before closing the application

---

## Technologies Used

| Item | Details |
|---|---|
| Language | Java (JDK 8 or higher) |
| GUI | Java Swing, AWT |
| Event Handling | `java.awt.event` package |
| Number formatting | `java.math.BigDecimal` |
| IDE (any) | NetBeans, Eclipse, IntelliJ IDEA, VS Code, or plain terminal |

---

## Project Structure

```
SimpleCalculator/
|-- SimpleCalculator.java   # Complete source code (single file)
|-- README.md               # Project documentation
```

The whole application is written in one class, `SimpleCalculator`, which contains an inner class `EventManager` that handles all events.

---

## How to Run

### Using the command line
```bash
javac SimpleCalculator.java
java SimpleCalculator
```

### Using an IDE
1. Create a new Java project.
2. Copy `SimpleCalculator.java` into the `src` folder.
3. Right-click the file and select **Run**.

> Make sure JDK 8 or higher is installed. Check with `java -version`.

---

## How to Use

1. Click the number buttons to enter a number.
2. Click an operator (`+`, `−`, `×`, `÷`), enter the second number, then click `=`.
3. The expression appears above the display, and finished calculations are added to the **History** panel.
4. Use `C` to reset everything, `CE` to clear only the current number, and `←` to delete the last digit.
5. Tick **Dark Mode** to switch the theme, or click **Exit** to close the application.

---

## Keyboard Shortcuts

| Key | Action |
|---|---|
| `0` to `9` | Enter digits |
| `+  -  *  /` | Operators |
| `.` | Decimal point |
| `Enter` or `=` | Calculate result |
| `%` | Percentage |
| `Backspace` | Delete last digit |
| `Esc` or `C` | Clear all |

---

## Event Handling Concept

In Java, event handling works in three parts:

1. **Event Source**: the component the user interacts with (button, check box, window, etc.)
2. **Event Listener**: an interface or adapter attached to the source, for example `ActionListener`
3. **Event Handler**: the method that runs when the event occurs, for example `actionPerformed()`

This project uses a central **`EventManager`** class. Its `registerListeners()` method attaches every listener, and its handler methods respond to each event.

| Listener | Event Source | Purpose |
|---|---|---|
| `ActionListener` | 24 calculator buttons, Clear History, Exit | Sends the button's action command to the calculator logic |
| `ItemListener` | Dark Mode check box | Switches between light and dark theme |
| `KeyListener` (`KeyAdapter`) | Main frame | Accepts input from the keyboard |
| `MouseListener` (`MouseAdapter`) | Calculator buttons | Changes button colour on hover (`mouseEntered`, `mouseExited`) |
| `WindowListener` (`WindowAdapter`) | Main window | Asks for confirmation before closing |

### Key design idea
Each button has an **action command** (for example `"7"`, `"+"`, `"sqrt"`). The `actionPerformed()` method passes `e.getActionCommand()` to a single `process()` method. Keyboard presses call the same `process()` method, so the calculator logic is written only once.

```java
@Override
public void actionPerformed(ActionEvent e) {
    process(e.getActionCommand());   // button click
}

// keyboard
addKeyListener(new KeyAdapter() {
    public void keyTyped(KeyEvent e) {
        process(String.valueOf(e.getKeyChar()));   // key press
    }
});
```

---

## How the Calculator Works

The calculator keeps its state in a few variables:

| Variable | Meaning |
|---|---|
| `current` | The number currently shown on the display |
| `operand1` | The first number, stored when an operator is pressed |
| `operator` | The pending operator (`+`, `-`, `*`, `/`) |
| `newInput` | `true` when the next digit should start a new number |
| `error` | `true` when the display is showing an error message |

**Example:** pressing `5`, `+`, `3`, `=`

1. `5` sets `current = "5"`.
2. `+` stores `operand1 = 5` and `operator = "+"`, and sets `newInput = true`.
3. `3` starts a new number, so `current = "3"`.
4. `=` calculates `5 + 3`, shows `8`, and adds `5 + 3 = 8` to the history.

---

## Swing Components Used

`JFrame`, `JPanel`, `JLabel`, `JTextField`, `JTextArea`, `JScrollPane`, `JButton`, `JCheckBox`, `JOptionPane`, `UIManager`

Layout managers: `BorderLayout`, `GridLayout`, `FlowLayout`

---

## Screenshots

> Add your screenshots here after running the application.

```
![Light Mode](screenshots/light.png)
![Dark Mode](screenshots/dark.png)
```

---

## Future Enhancements

- Scientific functions: sin, cos, tan, log, power, factorial
- Memory buttons (`MC`, `MR`, `M+`, `M-`)
- Save the calculation history to a file
- Unit and currency converter tabs
- Resizable window

---

## Author

**Name:** Your Name
**Class / Branch:** B.Tech (Your Branch), Year
**College:** Your College Name
**Guide:** Guide's Name
