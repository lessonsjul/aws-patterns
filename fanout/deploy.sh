#!/bin/bash

projectsFolders='confirmation-service
subscriber-service
'
if ! printf '%s' "$projectsFolders" |
  while IFS='' read -r projectFolder
  do
    ./mvnw -f $(dirname "$0")/$projectFolder clean package
    if [[ "$?" -ne 0 ]] ; then
      echo "Could not package ${projectFolder}";
      exit 1;
    fi
  echo "deployed ${projectFolder}"
  echo "======================="
  done; then exit 1;
fi

echo "======================="
echo "updating AWS components"
echo "======================="

samlocal deploy --force-upload -t template.yml --config-file samconfig.toml

if [[ "$?" -ne 0 ]] ; then
  echo "Could not deploy sam template";
  exit 1;
fi

samlocal local start-api -t template.yml