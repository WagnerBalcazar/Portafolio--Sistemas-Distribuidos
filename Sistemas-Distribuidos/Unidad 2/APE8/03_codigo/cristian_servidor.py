#!/usr/bin/env python3
"""Servidor UDP del algoritmo de Cristian para el laboratorio de tres VMs."""

import json
import socket
import time
from datetime import datetime, timezone

HOST = "0.0.0.0"
PORT = 5001


def utc(timestamp):
    return datetime.fromtimestamp(timestamp, timezone.utc).isoformat(timespec="milliseconds")


with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as server:
    server.bind((HOST, PORT))
    print(f"Cristian: servidor UDP escuchando en {HOST}:{PORT}", flush=True)
    while True:
        data, address = server.recvfrom(2048)
        t2 = time.time()
        try:
            request = json.loads(data.decode())
        except (UnicodeDecodeError, json.JSONDecodeError):
            request = {"node": "cliente"}
        node = request.get("node", "cliente")
        server.sendto(json.dumps({"t2": t2}).encode(), address)
        print(f"Solicitud de {node} {address}; t2={utc(t2)}", flush=True)
