# Java Swing Smart Snake Game With AI

A feature-rich Snake Game built using Java Swing.  
Includes advanced gameplay mechanics like difficulty levels, AI auto-solve using A* pathfinding, and wrong move prevention.

---

## • Features

- Main menu (Start / Exit)
- Multiple difficulty levels (Easy, Normal, Hard, Extreme)
- Reset game after losing
- Apples never spawn inside the snake
- Score tracking system
- Input handling for unintended self-collisions
- **Auto-Solve mode (A* pathfinding algorithm)**
- Visual path display for AI mode
- Step counter for AI navigation
- **Wrong Move Prevention system**

---

## • Technologies Used

- Java  
- Java Swing (GUI)  
- AWT (Graphics & Event Handling)
- Event Handling (ActionListener and KeyAdapter)
- Swing Timer (Handled the main game loop and frame updates)
- Object-Oriented Programming
- A* Search Algorithm
- Data Structures (like: PriorityQueue, HashSet, or ArrayList)

---

## • About This Project

This project was originally inspired by and based on a tutorial by Bro Code.

Watch the original tutorial here: https://youtu.be/bI6e6qjJ8JQ

However, the project has been **significantly extended and modified** beyond the original tutorial.

### • My Contributions

- Designed and implemented a **main menu system**
- Added **difficulty levels affecting game speed**
- Implemented **reset functionality after Game Over**
- Fixed apple spawning logic (no longer appears inside the snake)
- Developed an **Auto-Solve feature using the A\* algorithm**
- Added a **visual pathfinding system**
- Implemented a **Wrong Move Prevention system** with warning for dangerous moves
- Optimized input handling with cooldown logic to reduce unintended self-collisions

AI tools were used to assist with most implementations (especially pathfinding and optimization),  
but I fully understand how all parts of the code work and interact.

---

## • Notes

- The **Auto-Solve feature (A\*) has limitations**. The snake can trap itself as its body grows longer. Solving this would require more advanced pathfinding or predictive algorithms.

- Once a path is generated, it is **not dynamically updated**. This means the snake may continue following a longer path even if a shorter path becomes available later.

- The **Wrong Move Prevention system only detects immediate collisions**.  
  If the player continues moving toward danger without changing direction (e.g., heading straight into a wall or the snake’s body), the game will end.

- The system provides a **one-time warning** for each type of dangerous move. After that, the same input mistakes will not be accpeted.

- Although **self-collision issues are optimized**, rare unintended collisions can still occur if you changed directions and went back very quickly.

---

## • How to Run

1. Clone the repository

2. Open the project in your IDE

3. Run the `SnakeGame.java` file

---

## • License

This project is licensed under the MIT License — feel free to use and modify it with proper credit.