#!/bin/bash

# Multi-Objective Optimization Simulator
# Compile and Run Script (project root = MO_src)

echo "╔════════════════════════════════════════════════════════════╗"
echo "║  Multi-Objective Optimization Simulator                    ║"
echo "║  MOFA (Firefly) & MOHS (Harmony Search)                   ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Project root = parent of scripts/
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$( cd "$SCRIPT_DIR/.." && pwd )"
cd "$PROJECT_DIR"

echo -e "${YELLOW}Step 1: Compiling Java files (src/ -> bin/)...${NC}"
echo

# Compile all Java sources into bin/
javac -encoding UTF-8 -d bin src/*.java 2>&1

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Compilation successful!${NC}"
else
    echo -e "${RED}✗ Compilation failed. Please check for errors.${NC}"
    exit 1
fi

echo
echo "═══════════════════════════════════════════════════════════════"
echo "Select what to run:"
echo "  1) GUI Simulator (recommended for visualization)"
echo "  2) Command-line Experiment (comparison of algorithms)"
echo "  3) Experiment with CSV output (for plot_results.py)"
echo "  4) MOFA only (Firefly Algorithm)"
echo "  5) MOHS only (Harmony Search)"
echo "  6) Exit"
echo "═══════════════════════════════════════════════════════════════"
echo

read -p "Enter your choice [1-6]: " choice

case $choice in
    1)
        echo -e "\n${YELLOW}Starting GUI Simulator...${NC}"
        java -cp bin MOSimulator
        ;;
    2)
        echo -e "\n${YELLOW}Running Experiment (output -> results/)...${NC}"
        (cd results && java -cp ../bin MOExperiment)
        ;;
    3)
        echo -e "\n${YELLOW}Running Experiment with CSV output (-> results/)...${NC}"
        (cd results && java -cp ../bin MOExperimentWithOutput)
        ;;
    4)
        echo -e "\n${YELLOW}Running MOFA Demo...${NC}"
        java -cp bin MultiObjectiveFirefly
        ;;
    5)
        echo -e "\n${YELLOW}Running MOHS Demo...${NC}"
        java -cp bin MultiObjectiveHarmonySearch
        ;;
    6)
        echo "Exiting."
        exit 0
        ;;
    *)
        echo -e "${RED}Invalid choice. Exiting.${NC}"
        exit 1
        ;;
esac

echo
echo -e "${GREEN}Done!${NC}"
