#!/bin/zsh
set -e
cd "${0:A:h}"
PYTHON=${PYTHON:-python3}
RAW=../../build/guide-screenshots/clients
VARIANTS=("$@")
(( $# )) || VARIANTS=(en-light en-dark uk-light uk-dark pl-light pl-dark)
node web/client.mjs $RAW $VARIANTS
$PYTHON client_crop.py $RAW
