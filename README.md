# SPLMetricsTool
The tool for the SPL project that gathers the data we need

# Prerequisites 
Java: JDK 17 or later
Maven: 3.6 or later

# Setup and Installation
1. Clone the repo
2. Run: ```bash mvn clean compile```

# Run Instructions
Currently, I run it from vscode directly. If that is not an option you could run it directly from the binaries located in the folder target. Make sure to stay in the aspectj-metrics folder as you run it, because the script fails otherwise.

# Project structure
All source code is located in src/main/java/com/analyzer.
Projects that need to be analyzed are located in src/main/resources.
The tool currently checks this resources folder and considers every top-level folder and file in it as one project. It then runs the analysis on it and reports the results per project.
