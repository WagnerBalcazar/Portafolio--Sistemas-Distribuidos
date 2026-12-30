
import os
import time

# Carpeta de comunicación compartida (fuera de ambos proyectos)
CARPETA_COMUNICACION = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "comunicacion")
ARCHIVO_ENTRADA = os.path.join(CARPETA_COMUNICACION, "entrada_servidor.txt")
ARCHIVO_SALIDA = os.path.join(CARPETA_COMUNICACION, "salida_servidor.txt")

LATENCIA_SEGUNDOS = 2  # tiempo de espera simulando latencia de red


def escribir_archivo(ruta: str, contenido: str) -> None:
    """Escribe contenido en un archivo, creándolo si no existe."""
    with open(ruta, "w", encoding="utf-8") as f:
        f.write(contenido)


def leer_archivo(ruta: str) -> str:
    """Lee un archivo y devuelve su contenido. Devuelve '' si no existe."""
    try:
        with open(ruta, "r", encoding="utf-8") as f:
            return f.read().strip()
    except FileNotFoundError:
        return ""


def main():
    os.makedirs(CARPETA_COMUNICACION, exist_ok=True)

    print("=" * 60)
    print("  CLIENTE DE MENSAJES - Sistemas Distribuidos")
    print("  Escribe 'salir' para terminar.")
    print("=" * 60)

    while True:
        mensaje = input("\nMensaje a enviar: ").strip()

        if mensaje.lower() == "salir":
            print("Cerrando el cliente...")
            break
        if not mensaje:
            print("No se puede enviar un mensaje vacío.")
            continue

        # 1. Enviar el mensaje por medio del archivo compartido
        escribir_archivo(ARCHIVO_ENTRADA, mensaje)
        print("Mensaje enviado. Esperando respuesta del servidor...")

        # 2. Esperar (simulación de latencia)
        time.sleep(LATENCIA_SEGUNDOS)

        # 3. Leer la respuesta del servidor
        respuesta = leer_archivo(ARCHIVO_SALIDA)

        # 4. Mostrar el resultado (verificando que el servidor haya respondido)
        if respuesta:
            print(f"Respuesta del servidor: {respuesta}")
        else:
            print("El servidor no respondió. ¿Está en ejecución?")


if __name__ == "__main__":
    main()
