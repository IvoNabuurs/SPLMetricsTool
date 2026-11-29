#!/bin/bash

raw_file="tmp123.txt"
output_file="aspectj-metrics/src/main/resources/input_repos.txt"

# This function recursively finds all repos with .aj files and puts them in raw_file
# It can put in duplicate repos
search_range() {
  local min=$1
  local max=$2
  
  echo "Iteration of search range with min($min) and max($max)"
  
  local result=$(gh search code --extension aj --size "${min}..${max}" --limit 1000 --json repository --jq ".[].repository.nameWithOwner")
  local exit_code=$(echo $?)
  
  #echo "results: $result"
  
  #echo "Current progress: $min"
  sleep 60
  
  local count=$(echo "$result" | wc -l)
  if [ $count -ge 1000 ] && [ $min -lt $max ] && [ $exit_code -eq 0 ]; then
    local mid=$(( ($min + $max) / 2 ))
    search_range $min $mid
    search_range $((mid + 1)) $max
  else
    if [ $exit_code -ne 0 ]; then
      echo "Wrong exit code!"
      search_range $min $max
    else
      echo "$result" >> $raw_file
    fi
  fi
}

search_range 0 50000
gh search code --extension aj --size ">50000" --limit 500 --json repository --jq ".[].repository.nameWithOwner" >> $raw_file

sort -u $raw_file -o $raw_file
echo -n "Number of repos:"
cat $raw_file | wc -l 

