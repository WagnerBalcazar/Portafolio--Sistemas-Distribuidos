# Práctica 10: Algoritmo Bully

## Archivos

- `Proceso.java`: ID, estado y envío de mensajes del proceso.
- `Registro.java`: historial, conteos y estimación de tiempo.
- `Main.java`: escenarios, falla múltiple y comparación.
- `Dockerfile`: imagen Java para compilar y ejecutar el programa.

## Ejecutar con Java

Desde esta carpeta:

```bash
javac *.java
java Main
```

Opcionalmente, pasa la cantidad de procesos (mínimo 3), por ejemplo `java Main 6`.

## Ejecutar con Docker

```bash
docker build -t practica-bully .
docker run --rm practica-bully
```

En el escenario base con cinco procesos, falla P5 y P2 detecta la falla. P4 resulta coordinador y se envían 12 mensajes: 6 `ELECTION`, 3 `OK` y 3 `COORDINATOR`. El tiempo mostrado es una simulación: 10 ms por mensaje y 50 ms de timeout cuando una elección no recibe `OK`; no es tiempo real medido.

El programa también simula una falla múltiple y compara ejecuciones con 4, 5 y 6 procesos.
