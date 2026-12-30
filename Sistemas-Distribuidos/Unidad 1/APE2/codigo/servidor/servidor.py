
import os
import time

# Carpeta de comunicación compartida (fuera de ambos proyectos)
CARPETA_COMUNICACION = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "comunicacion")
ARCHIVO_ENTRADA = os.path.join(CARPETA_COMUNICACION, "entrada_servidor.txt")
ARCHIVO_SALIDA = os.path.join(CARPETA_COMUNICACION, "salida_servidor.txt")
ARCHIVO_ESTADO = os.path.join(CARPETA_COMUNICACION, ".estado_servidor.txt")

INTERVALO_REVISION = 1  # segundos entre revisiones del archivo


def procesar_mensaje(mensaje: str) -> str:
    """Procesa el mensaje convirtiéndolo a mayúsculas."""
    return mensaje.upper()


def leer_archivo(ruta: str) -> str:
    """Lee un archivo y devuelve su contenido. Maneja archivos vacíos o inexistentes."""
    try:
        with open(ruta, "r", encoding="utf-8") as f:
            contenido = f.read().strip()
    except FileNotFoundError:
        contenido = ""
    return contenido


def escribir_archivo(ruta: str, contenido: str) -> None:
    """Escribe contenido en un archivo, creándolo si no existe."""
    with open(ruta, "w", encoding="utf-8") as f:
        f.write(contenido)


def cargar_ultimo_procesado() -> str:
    """Recupera el último mensaje procesado (para no reprocesarlo tras reiniciar)."""
    return leer_archivo(ARCHIVO_ESTADO)


def main():
    os.makedirs(CARPETA_COMUNICACION, exist_ok=True)

    ultimo_mensaje = cargar_ultimo_procesado()

    print("=" * 60)
    print("  SERVIDOR DE MENSAJES - Sistemas Distribuidos")
    print("  Servicio en ejecución. Esperando mensajes del cliente...")
    print(f"  Entrada : {os.path.normpath(ARCHIVO_ENTRADA)}")
    print(f"  Salida  : {os.path.normpath(ARCHIVO_SALIDA)}")
    print("=" * 60)

    try:
        while True:  # El servicio se ejecuta continuamente
            contenido = leer_archivo(ARCHIVO_ENTRADA)

            # Detecta contenido nuevo (archivo vacío o mensaje ya procesado: ignorar)
            if contenido and contenido != ultimo_mensaje:
                print(f"[{time.strftime('%H:%M:%S')}] Mensaje recibido   : {contenido}")
                resultado = procesar_mensaje(contenido)
                escribir_archivo(ARCHIVO_SALIDA, resultado)
                escribir_archivo(ARCHIVO_ESTADO, contenido)
                ultimo_mensaje = contenido
                print(f"[{time.strftime('%H:%M:%S')}] Respuesta enviada  : {resultado}")

            time.sleep(INTERVALO_REVISION)
    except KeyboardInterrupt:
        print("\nServidor detenido por el usuario. Servicio finalizado.")


if __name__ == "__main__":
    main()
