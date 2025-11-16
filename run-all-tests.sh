#!/bin/bash

# Script to run tests in all framework projects and measure execution time

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Array to store results
declare -A results
declare -A statuses

# Projects to test
projects=("spring-speed" "quarkus-speed" "micronaut-speed" "ktor-speed")

echo "======================================"
echo "  JVM Framework Test Runner"
echo "======================================"
echo ""

# Run tests for each project
for project in "${projects[@]}"; do
    if [ -d "$project" ]; then
        echo -e "${BLUE}Testing $project...${NC}"
        cd "$project"

        # Record start time in nanoseconds
        start_time=$(date +%s.%N)

        # Run tests (use ./mvnw if available, otherwise mvn)
        if [ -f "./mvnw" ]; then
            if ./mvnw test; then
                statuses[$project]="PASSED"
            else
                statuses[$project]="FAILED"
            fi
        else
            if mvn test; then
                statuses[$project]="PASSED"
            else
                statuses[$project]="FAILED"
            fi
        fi

        # Record end time in nanoseconds
        end_time=$(date +%s.%N)

        # Calculate duration with decimal precision
        duration=$(awk "BEGIN {printf \"%.3f\", $end_time - $start_time}")
        results[$project]=$duration

        cd ..
        echo ""
    else
        echo -e "${RED}Directory $project not found, skipping...${NC}"
        echo ""
    fi
done

# Print summary
echo "======================================"
echo "  Test Execution Summary"
echo "======================================"
echo ""
printf "%-20s %-15s %-10s\n" "Project" "Duration" "Status"
echo "----------------------------------------------"

total_time="0"
for project in "${projects[@]}"; do
    if [ -n "${results[$project]}" ]; then
        duration=${results[$project]}
        status=${statuses[$project]}

        # Format duration with 2 decimal places
        duration_str=$(printf "%.2fs" $duration)

        # Color code status
        if [ "$status" = "PASSED" ]; then
            status_colored="${GREEN}${status}${NC}"
        else
            status_colored="${RED}${status}${NC}"
        fi

        printf "%-20s %-15s " "$project" "$duration_str"
        echo -e "$status_colored"

        total_time=$(awk "BEGIN {printf \"%.3f\", $total_time + $duration}")
    fi
done

echo "----------------------------------------------"
echo -e "Total time: ${YELLOW}$(printf "%.2fs" $total_time)${NC}"
echo ""
