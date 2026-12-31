#!/usr/bin/env python3
"""Nodos UDP con relojes vectoriales de tres componentes (PC1, PC2, PC3)."""
import argparse
import json
import socket

IPS = {"PC1": "192.168.1.10", "PC2": "192.168.1.11", "PC3": "192.168.1.12"}
PORT = 5004
INDEX = {name: index for index, name in enumerate(IPS)}

parser = argparse.ArgumentParser()
parser.add_argument("--mode", choices=("serve", "send", "status"), required=True)
parser.add_argument("--node", choices=tuple(IPS), required=True)
parser.add_argument("--to", choices=tuple(IPS))
parser.add_argument("--event", default="mensaje")
args = parser.parse_args()


def merge(local, incoming):
    return [max(a, b) for a, b in zip(local, incoming)]


if args.mode == "serve":
    clock = [0, 0, 0]
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as server:
        server.bind(("0.0.0.0", PORT))
        print(f"Vectores: {args.node} escuchando en UDP {PORT}; "
              "orden de componentes PC1,PC2,PC3", flush=True)
        while True:
            data, address = server.recvfrom(4096)
            try:
                message = json.loads(data.decode())
                op = message.get("op")
                if op == "STATUS":
                    reply = {"node": args.node, "vector": clock}
                elif op == "EVENT":
                    clock = merge(clock, message["vector"])
                    clock[INDEX[args.node]] += 1
                    print(f"{args.node} recibe {message['event']} desde "
                          f"{message['from']}: {clock}", flush=True)
                    reply = {"node": args.node, "vector": clock}
                elif op == "SEND":
                    target = message["to"]
                    clock[INDEX[args.node]] += 1
                    sent = clock.copy()
                    event = {"op": "EVENT", "from": args.node,
                             "event": message["event"], "vector": sent}
                    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as peer:
                        peer.settimeout(4)
                        peer.sendto(json.dumps(event).encode(), (IPS[target], PORT))
                        data, _ = peer.recvfrom(4096)
                    received = json.loads(data.decode())
                    reply = {"from": args.node, "to": target,
                             "event": message["event"], "sent_vector": sent,
                             "receiver_vector": received["vector"]}
                    print(f"{args.node} envía {message['event']} a {target}: "
                          f"vector enviado {sent}; receptor {received['vector']}",
                          flush=True)
                else:
                    reply = {"error": "operación desconocida"}
                server.sendto(json.dumps(reply).encode(), address)
            except (ValueError, KeyError, OSError, json.JSONDecodeError) as exc:
                server.sendto(json.dumps({"error": str(exc)}).encode(), address)
else:
    if args.mode == "send" and not args.to:
        parser.error("--to es obligatorio con --mode send")
    command = {"op": "STATUS"} if args.mode == "status" else {
        "op": "SEND", "to": args.to, "event": args.event}
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as client:
        client.settimeout(6)
        client.sendto(json.dumps(command).encode(), ("127.0.0.1", PORT))
        data, _ = client.recvfrom(4096)
    reply = json.loads(data.decode())
    if "error" in reply:
        raise SystemExit(reply["error"])
    if args.mode == "status":
        print(f"{args.node} vector actual (PC1,PC2,PC3): {reply['vector']}")
    else:
        print(f"Evento {reply['event']}: {reply['from']} -> {reply['to']}")
        print(f"Vector al enviar (PC1,PC2,PC3): {reply['sent_vector']}")
        print(f"Vector al recibir (PC1,PC2,PC3): {reply['receiver_vector']}")
