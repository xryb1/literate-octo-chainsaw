# ECO_SYS - Vitality Simulator
**IPT Final Lab 1 - Ecosystem Simulation with Weather Integration**

## Overview
ECO_SYS is a standalone Java Swing application that simulates a grid-based ecosystem. It features three distinct species with unique behaviors and dynamically adapts its simulation logic based on real-world weather data fetched via an external API.

## Features
- **Grid-Based Cellular Automata**:
    - **Producers (Green)**: Spread to adjacent cells. Growth speed is influenced by weather.
    - **Consumers (Red)**: Hunt for Producers. They require energy to survive and will perish if they cannot find food.
    - **Obstacles (Blue)**: Static elements that block movement and growth.
- **Real-Time Weather Sync**: Uses Java's `HttpClient` to fetch live data from a public weather API. 
    - *Rain* -> Boosts Producer growth.
    - *Heat Waves* -> Increases Consumer energy consumption and slows growth.
- **Interactive Brush Tool**: Paint cells directly onto the canvas in real-time.
- **Modern UI**: Dark-themed management console with a live log area.

## How to Run
Ensure you have Java 11 or higher installed on your system.

1. **Compile the project**:
   ```bash
   javac EcoSys.java SimulationEngine.java WeatherService.java
   ```

2. **Run the application**:
   ```bash
   java EcoSys
   ```

## Files Included
- `EcoSys.java`: Main UI and Entry Point.
- `SimulationEngine.java`: Backend logic for the ecosystem rules.
- `WeatherService.java`: External API handler for weather data.
- `idea.md`: Project specifications.

---
**Developed for IPT Final Lab**
