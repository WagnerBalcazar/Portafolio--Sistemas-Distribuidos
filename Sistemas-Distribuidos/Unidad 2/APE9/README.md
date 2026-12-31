# APE 9 — Algoritmos de exclusión mutua

## ¿En qué consiste?

La práctica compara tres formas de coordinar el acceso de varios procesos a
una sección crítica para que no entren simultáneamente:

1. **Servidor centralizado:** un proceso coordinador concede y libera permisos.
2. **Ricart–Agrawala:** los nodos intercambian solicitudes y respuestas,
   ordenadas mediante relojes lógicos de Lamport.
3. **Anillo de token:** el permiso circula entre los nodos como un token.

Se observan los mensajes, la concurrencia, los puntos únicos de falla y el
posible riesgo de inanición.

## Requisitos

Python 3.8 o superior. El informe indica que se utilizan módulos de la biblioteca
estándar de Python (`multiprocessing`, `queue`, `time`, `random` y `sys`), por
lo que no se requiere instalar paquetes externos.

## Ejecución

El informe [`APE09_Balcazar_Wagner_SD.pdf`](APE09_Balcazar_Wagner_SD.pdf) incluye
el código fuente en su sección de procedimiento. En esta carpeta no se encontró
un archivo `.py` independiente; por eso el código del PDF no se puede ejecutar
directamente desde aquí. Para correrlo, primero se debe guardar el código como
`algoritmos_exclusion.py` y luego ejecutar:

```bash
python3 algoritmos_exclusion.py
```

El programa muestra un menú: opción `1` para servidor centralizado, `2` para
Ricart–Agrawala y `3` para anillo de token. El PDF contiene el material de
referencia, pero su formato puede alterar la indentación al copiar el código;
hay que revisarla antes de ejecutarlo.
