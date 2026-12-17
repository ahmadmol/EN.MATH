"""Local preview server for the L3 redesign: static files with caching turned off, so every reload shows the latest design.
Run: python serve.py [port]   (default 8733, bound to 127.0.0.1 only)."""
import functools
import http.server
import os
import sys


class NoCache(http.server.SimpleHTTPRequestHandler):
    def end_headers(self):
        self.send_header("Cache-Control", "no-store, max-age=0")
        super().end_headers()

    def log_message(self, fmt, *args):
        pass


if __name__ == "__main__":
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8733
    root = os.path.dirname(os.path.abspath(__file__))
    handler = functools.partial(NoCache, directory=root)
    http.server.ThreadingHTTPServer.allow_reuse_address = True
    with http.server.ThreadingHTTPServer(("127.0.0.1", port), handler) as srv:
        print(f"EN.MATH L3 studio: http://127.0.0.1:{port}/index.html", flush=True)
        srv.serve_forever()
