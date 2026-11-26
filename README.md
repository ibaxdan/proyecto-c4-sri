# Sistema de Consultas SRI - ANT (Arquitectura C4)

Proyecto full-stack para validacion de contribuyentes Persona Natural (SRI), consulta resiliente de puntos de licencia (ANT) con patron **Cache-Aside + Fallback** en **Upstash Redis**, y consulta de matriculacion vehicular (SRI).

## Estructura del Proyecto

- `backend/` — API REST en **Java 17 + Spring Boot 3.4.4** (puerto `8080`, CORS habilitado para `http://localhost:4200`)
  - Modulo `sri`: integracion REST con los servicios de Catastro y Matriculacion Vehicular del SRI.
  - Modulo `ant`: web scraping con **Jsoup** al portal de la ANT + patron **Cache-Aside con Fallback** sobre **Upstash Redis (TLS)**.
- `frontend/` — Aplicacion SPA en **Angular 19** (puerto `4200`).

## Ejecucion Local

### Backend (`http://localhost:8080`)
```powershell
cd backend
mvn spring-boot:run
```
Variables de entorno opcionales para sobreescribir Upstash Redis: `UPSTASH_REDIS_HOST`, `UPSTASH_REDIS_PORT`, `UPSTASH_REDIS_PASSWORD`.

### Frontend (`http://localhost:4200`)
```powershell
cd frontend
npm install
npm start
```
"# proyecto-c4-sri" 
