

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

