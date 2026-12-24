#!/usr/bin/env python3
"""HifzPad server (optional progress sync): index.html + per-device progress sync.

GET  /                -> index.html
GET  /index.html      -> index.html
GET  /api/state?d=KEY -> states/KEY.json (200) or 204 if none
POST /api/state?d=KEY -> save body to states/KEY.json (atomic)
anything else         -> 404
"""
import json
import os
import re
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

HERE = os.path.dirname(os.path.abspath(__file__))
INDEX = os.path.join(HERE, "index.html")
STATE_DIR = os.path.join(HERE, "states")
os.makedirs(STATE_DIR, exist_ok=True)


def safe_key(qs):
    d = (qs.get("d") or ["default"])[0]
    d = re.sub(r"[^a-zA-Z0-9_-]", "", d)[:24]
    return d or "default"


class Handler(BaseHTTPRequestHandler):
    server_version = "hifzpad"

    def _send(self, code, ctype=None, body=b""):
        self.send_response(code)
        self.send_header("Cache-Control", "no-store")
        if ctype:
            self.send_header("Content-Type", ctype)
            self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        if body:
            self.wfile.write(body)

    def do_GET(self):
        u = urlparse(self.path)
        if u.path in ("/", "/index.html"):
            with open(INDEX, "rb") as f:
                self._send(200, "text/html; charset=utf-8", f.read())
            return
        if u.path == "/api/state":
            p = os.path.join(STATE_DIR, safe_key(parse_qs(u.query)) + ".json")
            if os.path.exists(p):
                with open(p, "rb") as f:
                    self._send(200, "application/json", f.read())
            else:
                self._send(204)
            return
        self._send(404)

    def do_POST(self):
        u = urlparse(self.path)
        if u.path != "/api/state":
            self._send(404)
            return
        n = int(self.headers.get("Content-Length", "0") or 0)
        body = self.rfile.read(n) if n else b""
        try:
            json.loads(body)
        except Exception:
            self._send(400)
            return
        p = os.path.join(STATE_DIR, safe_key(parse_qs(u.query)) + ".json")
        tmp = p + ".tmp"
        with open(tmp, "wb") as f:
            f.write(body)
        os.replace(tmp, p)
        self._send(204)

    def log_message(self, *a):
        pass


if __name__ == "__main__":
    print("AMC demo on http://0.0.0.0:8765  (states: %s)" % STATE_DIR, flush=True)
    ThreadingHTTPServer(("0.0.0.0", 8765), Handler).serve_forever()
