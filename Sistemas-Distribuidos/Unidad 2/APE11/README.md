# APE 11 — Tolerancia a fallas bizantinas

## ¿En qué consiste?

La práctica modela cuatro nodos distribuidos que votan sobre una decisión.
Algunos nodos pueden ser bizantinos y enviar votos distintos a diferentes
receptores. Se comparan escenarios con cero, uno y dos nodos bizantinos,
observando los votos, las decisiones de los nodos honestos y si se conserva la
propiedad de acuerdo. También se muestra el límite teórico `N ≥ 3f + 1`.

La simulación es didáctica: no implementa PBFT ni debe utilizarse para
transacciones reales.

## Ejecución

Se requiere Docker con Docker Compose. Desde esta carpeta, levanta el
coordinador y los cuatro nodos:

```bash
cd codigo
docker compose up --build
```

Con el coordinador disponible en `http://localhost:18086`, ejecuta cada
escenario desde otra terminal:

```bash
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=0'
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=1'
curl -X POST 'http://localhost:18086/api/laboratorio/consenso?bizantinos=2'
```

Cada solicitud devuelve votos y decisiones en JSON. Para detener los
contenedores, desde `codigo/` ejecuta:

```bash
docker compose down
```

El código Java, los servicios y la configuración de Compose están en
[`codigo/`](codigo/); allí también hay un README con más detalles.
