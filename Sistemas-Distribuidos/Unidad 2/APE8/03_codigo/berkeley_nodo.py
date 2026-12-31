#!/usr/bin/env python3
"""Servicio participante del algoritmo de Berkeley; no cambia el reloj del SO."""
import argparse
import json
import socket
import time

parser = argparse.ArgumentParser()
parser.add_argument("--node", required=True)
parser.add_argument("--offset", type=float, required=True,
                    help="desfase simulado del reloj local, en segundos")
parser.add_argument("--port", type=int, default=5002)
args = parser.parse_args()

with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as sock:
    sock.bind(("0.0.0.0", args.port))
    print(f"Berkeley: {args.node} escuchando en UDP {args.port}; "
          f"desfase simulado {args.offset:+.1f} s", flush=True)
    while True:
        data, addr = sock.recvfrom(2048)
        try:
            msg = json.loads(data.decode())
            if msg.get("op") == "QUERY":
                reply = {"node": args.node, "time": time.time() + args.offset}
            elif msg.get("op") == "ADJUST":
                adjustment = float(msg["adjustment"])
                args.offset += adjustment
                reply = {"node": args.node, "offset": args.offset,
                         "applied_simulated": adjustment}
                print(f"Ajuste simulado {adjustment:+.3f} s; "
                      f"desfase resultante {args.offset:+.3f} s", flush=True)
            else:
                reply = {"error": "operación desconocida"}
            sock.sendto(json.dumps(reply).encode(), addr)
        except (ValueError, KeyError, json.JSONDecodeError) as exc:
            sock.sendto(json.dumps({"error": str(exc)}).encode(), addr)
