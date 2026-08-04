"""Local CSRF demo page. Use only with this training project."""
from http.server import BaseHTTPRequestHandler, HTTPServer

PAGE = b"""<!doctype html>
<html lang=\"en\"><meta charset=\"utf-8\"><title>Local CSRF Demo</title>
<h1>Controlled CSRF Demo Page</h1>
<p>When this page loads, the browser automatically submits a form
to the local Java backend.
This page does not know or see the HttpOnly cookie.</p>
<form
    id="csrfForm"
    action="http://localhost:8080/api/csrf/change-status"
    method="POST">

    <input
        type="hidden"
        name="status"
        value="Changed through CSRF">
</form>

<script>
    document.querySelector('#csrfForm').submit();
</script>
</html>"""


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Length", str(len(PAGE)))
        self.end_headers()
        self.wfile.write(PAGE)


print("CSRF demo page: http://127.0.0.1:5050")
HTTPServer(("127.0.0.1", 5050), Handler).serve_forever()
