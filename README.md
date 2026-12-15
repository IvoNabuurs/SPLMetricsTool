# SPLMetricsTool
The tool for the SPL project that gathers the data we need

# Prerequisites 
Java: JDK 17 or later
Maven: 3.6 or later
Python: 3.14.6 (other version might work as well, but are not tested) (including the pandas and numpy libraries).

# Setup and Installation
1. Clone the repo
2. Run: ```bash mvn clean compile```

# Run Instructions
Currently, I run it from vscode directly. If that is not an option you could run it directly from the binaries located in the folder target. Make sure to stay in the aspectj-metrics folder as you run it, because the script fails otherwise.

# Project structure
The bash script that was used to obtain the repositories is in the top-level along with an output file containing all repositories.
All source code is located in src/main/java/com/analyzer.
The Python file that process the CSV file containing all the data from all repositories is located in src/main
All other files are located in src/main/resources. This includes testing files and folders that start with test in their name. The CSV file with all statistics lives here as well. Then there are three more files: the input\_repos.txt contains all repos gathered using the bash script, the filteredRepos.txt file contains the rankings, the output\_stats\_run.txt provides the output when we ran the Java tool.
