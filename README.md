# Sistema de Consultas SRI - ANT (Arquitectura C4)

Proyecto full-stack para validacion de contribuyentes Persona Natural (SRI), consulta resiliente de puntos de licencia (ANT) con patron **Cache-Aside + Fallback** en **Upstash Redis**, y consulta de matriculacion vehicular (SRI).

- **Repositorio GitHub:** https://github.com/ibaxdan/proyecto-c4-sri
- **Diagrama C4 Nivel 1 (Contexto - IcePanel):** https://app.icepanel.io/landscapes/1XyAYca382RoP0Dp6sjj/versions/latest/diagrams/editor?diagram=y4YvXitTpw&model=kS54pg4Vqm
- **Diagrama C4 Nivel 2 (Contenedores - IcePanel):** https://app.icepanel.io/landscapes/1XyAYca382RoP0Dp6sjj/versions/latest/diagrams/editor?diagram=3daf4gqMWK&model=S03gOpPepr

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
