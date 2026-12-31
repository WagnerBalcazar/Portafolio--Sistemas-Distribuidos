#!/usr/bin/env python3
"""Envía tres eventos con reloj lógico de Lamport y recibe confirmaciones."""
import argparse
import json
import socket

parser = argparse.ArgumentParser()
parser.add_argument("--node", required=True, help="PC1, PC2 o PC3")
parser.add_argument("--server", default="192.168.1.10")
parser.add_argument("--port", type=int, default=5003)
args = parser.parse_args()

clock = 0
with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as client:
    client.settimeout(5)
    for sequence in range(1, 4):
        clock += 1
        message = {"node": args.node, "sequence": sequence, "clock": clock}
        client.sendto(json.dumps(message).encode(), (args.server, args.port))
        data, _ = client.recvfrom(2048)
        reply = json.loads(data.decode())
        if "clock" not in reply:
            raise SystemExit(f"Respuesta inesperada: {reply}")
        clock = max(clock, int(reply["clock"])) + 1
        print(f"{args.node} envía mensaje {sequence}: C enviado={message['clock']}; "
              f"recibe C={reply['clock']}; reloj local actualizado C={clock}")
print(f"{args.node}: 3 mensajes enviados; reloj lógico final C={clock}")
