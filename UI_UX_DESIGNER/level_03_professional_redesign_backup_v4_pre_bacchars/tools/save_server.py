"""Dev-only helper for tools/char3d.html: receives rendered character images and writes them to assets/chars/.
Run: python tools/save_server.py   (listens on 127.0.0.1:8735; not part of the deployed site)."""
import http.server, os, re, urllib.parse

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'assets', 'chars')
NAME = re.compile(r'^[a-z0-9-]+\.(webp|png|json)$')


class H(http.server.BaseHTTPRequestHandler):
    def _cors(self):
        self.send_header('Access-Control-Allow-Origin', 'http://localhost:8733')
        self.send_header('Access-Control-Allow-Methods', 'POST, OPTIONS')
        self.send_header('Access-Control-Allow-Headers', 'Content-Type')

    def do_OPTIONS(self):
        self.send_response(204); self._cors(); self.end_headers()

    def do_POST(self):
        q = urllib.parse.parse_qs(urllib.parse.urlparse(self.path).query)
        name = (q.get('name') or [''])[0]
        if not NAME.match(name):
            self.send_response(400); self._cors(); self.end_headers(); return
        n = int(self.headers.get('Content-Length', 0))
        os.makedirs(ROOT, exist_ok=True)
        with open(os.path.join(ROOT, name), 'wb') as f:
            f.write(self.rfile.read(n))
        self.send_response(200); self._cors(); self.end_headers(); self.wfile.write(b'ok')

    def log_message(self, *a):
        pass


if __name__ == '__main__':
    http.server.ThreadingHTTPServer(('127.0.0.1', 8735), H).serve_forever()
