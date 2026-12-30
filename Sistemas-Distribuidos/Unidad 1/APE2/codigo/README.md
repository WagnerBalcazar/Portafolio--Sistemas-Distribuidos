

```
APE2_SistemasDistribuidos/
├── servidor/
│   └── servidor.py            # Proceso servidor (servicio activo)
├── cliente/
│   └── cliente.py             # Proceso cliente
├── comunicacion/              # Carpeta compartida, FUERA de ambos proyectos
│   ├── entrada_servidor.txt   # Canal cliente -> servidor
│   ├── salida_servidor.txt    # Canal servidor -> cliente
│   └── .estado_servidor.txt   # Memoria del servidor (evita reprocesar mensajes)
└── README.md
```

## Cómo ejecutar

**Terminal 1 (servidor):**
```bash
cd servidor
python3 servidor.py
```

**Terminal 2 (cliente):**
```bash
cd cliente
python3 cliente.py
```

> Debe ejecutarse **primero el servidor**, luego el cliente.
> El cliente no necesita saber cómo funciona internamente el servidor:
> solo usa los archivos `entrada_servidor.txt` (escribe) y
> `salida_servidor.txt` (lee).

## Funcionamiento

1. El cliente pide un mensaje al usuario y lo escribe en `entrada_servidor.txt`.
2. El servidor, que revisa el archivo periódicamente (cada 1 s), detecta que hay
   contenido nuevo.
3. El servidor procesa el mensaje (lo convierte a **mayúsculas**) y escribe el
   resultado en `salida_servidor.txt`.
4. El cliente espera 2 s (latencia simulada), lee la respuesta y la muestra en
   pantalla.
5. El servidor guardará el último mensaje procesado, de modo que **no
   reprocesa el mismo mensaje**; y si el archivo está vacío simplemente sigue
   esperando.

## Respuestas a las preguntas de control

1. **¿Qué significa que cliente y servidor estén desacoplados?**
   Que cada componente funciona de manera independiente: el cliente no sabe
   cómo procesa internamente el servidor, y el servidor no sabe quién envía los
   mensajes. Solo comparten el contrato de comunicación (los archivos de
   entrada y salida). Se pueden modificar, compilar o ejecutar por separado,
   incluso en distinto momento.

2. **¿Qué ventajas tiene desarrollar componentes por separado?**
   Favorece la modularidad y la reutilización, permite repartir el trabajo
   entre distintos desarrolladores, simplifica las pruebas de cada componente,
   facilita el mantenimiento y la sustitución de una parte sin afectar a la
   otra (bajo acoplamiento, alta cohesion).

3. **¿Qué problemas pueden surgir al integrar sistemas independientes?**
   Desincronización (el cliente lee antes de que el servidor responda),
   interpretaciones distintas del formato de datos, problemas de rutas o
   permisos de los archivos, condiciones de carrera y la ausencia de un
   mecanismo claro de confirmación (acuse de recibo).

4. **¿Qué sucede si el servidor no está ejecutándose?**
   El cliente escribe el mensaje y espera, pero el archivo de salida nunca se
   actualiza; tras su tiempo de espera el cliente obtiene como respuesta "" o
   una respuesta antigua (stale). El cliente muestra "El servidor no respondió"
   porque no hay un servicio activo consumiendo la entrada.

5. **¿Cómo se simula la comunicación en esta práctica?**
   Se simula una comunicación indirecta: no hay red ni sockets, solo un medio
   compartido (archivos de texto). Escribir en `entrada_servidor.txt` es el
   envío del mensaje, la revisión periódica del archivo es la recepción, y
   `salida_servidor.txt` es el canal de vuelta. Además se añaden pausas
   (`time.sleep`) para simular la latencia de red.

6. **¿Qué limitaciones tiene este modelo frente a uno real?**
   No es tiempo real ni paralelo: todo se coordina con esperas (polling).
   Solo un mensaje puede estar «en tránsito», es decir, no hay colas ni
   mensajes identificables por cliente. Sin acuse de recibo ni control de
   integridad, y sí es sensible a conflictos de escritura y a la latencia
   del intervalo de revisión del archivo.

7. **¿Cómo se podría mejorar la sincronización?**
   Usando señales de sincronización (lock files), marcas de tiempo o
   identificadores únicos por mensaje, mecanismos de vigilancia de archivos
   (inotify/watchdog) en lugar de polling, buzones con colas de mensajes, o
   directamente sockets/RPC con protocolos de petición–respuesta (ej. HTTP).

8. **¿Qué pasaría si múltiples clientes usan el sistema?**
   Los mensajes se sobrescribirían entre sí en el archivo (condición de
   carrera) y las respuestas se mezclarían: un cliente podría leer la
   respuesta destinada a otro. Con múltiples clientes harían falta buzones o
   colas por cliente, control de acceso exclusivo (locks) mediante archivos de
   marca, y un protocolo que identifique a cada cliente y mensaje para que
   cada respuesta llegue a su emisor correcto.
