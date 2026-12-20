#!/bin/bash
# Web sürümünün kullandığı eticaret.jar dosyasını oluşturur.
# Java kodu değişince çalıştırılır:  ./web/hazirla.sh
# JavaFX'e bağlı sınıflar (Main, controller) jar'a girmez; tarayıcıda JavaFX çalışmaz.
set -e
cd "$(dirname "$0")/.."

./mvnw -q compile

jar --create --file web/eticaret.jar \
    -C target/classes eticaret/arayuzler \
    -C target/classes eticaret/dosya \
    -C target/classes eticaret/istisnalar \
    -C target/classes eticaret/model \
    -C target/classes eticaret/servis

echo "web/eticaret.jar hazır."
