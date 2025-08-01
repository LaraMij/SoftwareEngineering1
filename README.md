# SoftwareEngineering1
AI Treasure Hunt: 
This project is a Java-based client/server game developed for a software engineering course. Two AI-controlled clients compete autonomously to complete identical objectives on a shared game map—without any human interaction during gameplay.

Each AI must:

Explore its half of the map,

Find and collect its hidden treasure,

Locate and conquer the enemy castle.

The game uses a classic client/server architecture:

The server manages game state, synchronizes clients, validates rules, and enforces turn-based logic.

The clients are implemented as autonomous AI agents, generating map halves and navigating the game world based on algorithms.

Key Features
⚔️ AI vs. AI:  Fully autonomous gameplay without human input after startup.

🗺️ Dynamic Map Generation: Each AI randomly generates half the map; the server merges them.

🔁 Turn-Based System: Each client takes alternating actions (move, explore, or share map data).

⏱️ Time Constraints: Each game lasts a maximum of 320 turns and 10 minutes.

🧠 CLI Visualization: Real-time map rendering and game state updates via command line.

Technologies
Language: Java

Architecture: Client/Server

Interaction: Command Line Interface

Purpose
This project was built in the context of a software engineering class. 
