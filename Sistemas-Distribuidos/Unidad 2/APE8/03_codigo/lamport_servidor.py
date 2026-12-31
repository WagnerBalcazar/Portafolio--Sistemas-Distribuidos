#!/usr/bin/env python3
"""Receptor Lamport central para el laboratorio de tres nodos (UDP)."""
import json
import socket

HOST = "0.0.0.0"
PORT = 5003
clock = 0

with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as server:
    server.bind((HOST, PORT))
    print(f"Lamport: receptor PC1 escuchando en UDP {PORT}", flush=True)
    while True:
        data, address = server.recvfrom(2048)
        try:
            message = json.loads(data.decode())
            incoming = int(message["clock"])
            clock = max(clock, incoming) + 1
            response = {"clock": clock, "node": "PC1"}
            server.sendto(json.dumps(response).encode(), address)
            print(f"Recibido {message['node']} mensaje {message['sequence']}: "
                  f"C={incoming}; PC1 actualiza C={clock}", flush=True)
        except (ValueError, KeyError, json.JSONDecodeError) as exc:
            server.sendto(json.dumps({"error": str(exc)}).encode(), address)
