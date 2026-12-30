# Código de la APE 11 — Tolerancia a fallas bizantinas

Esta carpeta contiene el código Java/Spring Boot de la práctica: cuatro nodos
de laboratorio y un servicio coordinador. Los archivos se copiaron desde el
proyecto local `Descargas/SyncChat-`; se conservaron allí también para no
interrumpir ese proyecto.

## Ejecutar

Se necesita Docker con Compose. Desde esta carpeta:

```bash
docker compose up --build
```

Cuando el coordinador esté disponible en `http://localhost:18086`, se pueden
probar los escenarios con 0, 1 y 2 nodos bizantinos:

```bash
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=0'
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=1'
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=2'
```

Para detener los contenedores, ejecutar `docker compose down`.

El coordinador implementa el algoritmo Bully y la simulación didáctica de
votación bizantina. La votación no es una implementación de PBFT ni debe usarse
para transacciones reales.
