#!/bin/bash
# Levanta los dos microservicios (Mac/Linux). Para cerrarlos: Ctrl+C
cd backend/ms-catalogo && mvn spring-boot:run &
sleep 20
cd backend/ms-gastos && mvn spring-boot:run
