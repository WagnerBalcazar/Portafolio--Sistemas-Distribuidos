#!/usr/bin/env python3
"""Cliente UDP del algoritmo de Cristian; simula desfase sin cambiar el SO."""

import argparse
import json
import socket
import time
from datetime import datetime, timezone

parser = argparse.ArgumentParser(description="Cliente de Cristian")
parser.add_argument("--node", default="PC2", help="Nombre del nodo")
parser.add_argument("--offset", type=float, default=-120.0,
                    help="Desfase simulado del reloj local, en segundos")
parser.add_argument("--server", default="192.168.1.10", help="IP del servidor PC1")
args = parser.parse_args()

PORT = 5001


def utc(timestamp):
    return datetime.fromtimestamp(timestamp, timezone.utc).isoformat(timespec="milliseconds")


with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as client:
    client.settimeout(5)
    t1 = time.time() + args.offset
    client.sendto(json.dumps({"node": args.node}).encode(), (args.server, PORT))
    data, _ = client.recvfrom(2048)
    t3 = time.time() + args.offset

reply = json.loads(data.decode())
t2 = reply["t2"]
rtt = t3 - t1
delay = rtt / 2
corrected = t2 + delay
offset_estimate = corrected - t3

print(f"Nodo: {args.node}; desfase simulado inicial: {args.offset:+.3f} s")
print(f"t1 local antes de solicitar: {utc(t1)}")
print(f"t2 informado por PC1:       {utc(t2)}")
print(f"t3 local al recibir:        {utc(t3)}")
print(f"RTT medido: {rtt * 1000:.3f} ms; retardo estimado: {delay * 1000:.3f} ms")
print(f"Hora corregida estimada:    {utc(corrected)}")
print(f"Ajuste estimado al reloj simulado: {offset_estimate:+.6f} s")
print("Nota: no se modifica el reloj real de Ubuntu.")
