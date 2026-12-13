"""Serve eight distinct JPEGs on localhost with a controlled delay."""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import threading
import time
from zipfile import ZipFile

apk = Path(__file__).resolve().parents[3] / "apks/InAndOn-2.36-arm64-test.apk"
names = "500335 300021 600411 300091 300155 106045 100021 900021".split()
with ZipFile(apk) as archive:
    pictures = {f"/picture/singer/probe-{i}.jpg": archive.read(f"assets/singers/{name}.jpg")
                for i, name in enumerate(names)}

lock = threading.Lock()
active = 0


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        global active
        content = pictures.get(self.path)
        if content is None:
            self.send_error(404)
            return
        with lock:
            active += 1
            print(f"GET {self.path} active={active}", flush=True)
        try:
            time.sleep(0.35)
            self.send_response(200)
            self.send_header("Content-Type", "image/jpeg")
            self.send_header("Content-Length", str(len(content)))
            self.end_headers()
            self.wfile.write(content)
        finally:
            with lock:
                active -= 1


if __name__ == "__main__":
    ThreadingHTTPServer(("127.0.0.1", 18766), Handler).serve_forever()
