#!/usr/bin/env python3
"""Coordinador Berkeley para PC1; consulta y ajusta PC2/PC3 vía UDP."""
import json
import socket
import time

NODES = [("PC2", "192.168.1.11"), ("PC3", "192.168.1.12")]
PORT = 5002
TIMEOUT = 3


def request(sock, ip, message):
    sock.sendto(json.dumps(message).encode(), (ip, PORT))
    data, _ = sock.recvfrom(2048)
    return json.loads(data.decode())


with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as sock:
    sock.settimeout(TIMEOUT)
    coordinator_time = time.time()
    values = [("PC1", coordinator_time)]
    print("Ronda Berkeley: PC1 consulta a PC2 y PC3")
    for name, ip in NODES:
        try:
            response = request(sock, ip, {"op": "QUERY"})
            values.append((name, response["time"]))
            print(f"Consulta {name} ({ip}): recibida")
        except (socket.timeout, OSError, KeyError, json.JSONDecodeError) as exc:
            print(f"No se pudo consultar {name} ({ip}): {exc}")

    if len(values) != 3:
        raise SystemExit("Se requieren respuestas de PC2 y PC3; no se aplicaron ajustes.")

    average = sum(value for _, value in values) / len(values)
    print("\nDesfases estimados respecto al promedio:")
    for name, value in values:
        print(f"  {name}: {average - value:+.3f} s")
    print("\nPC1 coordina: envía a cada participante su ajuste simulado.")
    for name, ip in NODES:
        value = next(value for node, value in values if node == name)
        adjustment = average - value
        try:
            response = request(sock, ip, {"op": "ADJUST", "adjustment": adjustment})
            print(f"  {name}: ajuste {response['applied_simulated']:+.3f} s; confirmado")
        except (socket.timeout, OSError, KeyError, json.JSONDecodeError) as exc:
            print(f"  {name}: no se confirmó el ajuste: {exc}")

print("Relojes reales de Ubuntu sin cambios.")
