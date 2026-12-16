"""Local-only TLS contract test. Uses a temporary JDK truststore, never the OS trust store."""
from email.parser import BytesParser
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
import ssl
import json
import subprocess
import sys
import tempfile
import threading


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        self.server.paths.append(self.path)
        content = self.rfile.read(int(self.headers['Content-Length']))
        parts = BytesParser().parsebytes(
            b"Content-Type: " + self.headers['Content-Type'].encode() + b"\r\n\r\n" + content)
        fields = {p.get_param('name', header='content-disposition'): p.get_payload(decode=True)
                  for p in parts.get_payload()}
        assert set(fields) == {'file', 'model', 'language', 'response_format'}
        if self.path == '/v1/audio/transcriptions':
            assert not self.headers.get('Authorization')
            assert fields['language'] == b'en' and fields['model'] == b'tiny'
            cli, model, sample = self.server.live
            wav = self.server.tmp / 'sample.wav'
            wav.write_bytes(fields['file'])
            assert fields['file'][44:] == sample.read_bytes()
            text = subprocess.check_output([cli, '-m', model, '-l', 'en', '-nt', '-np',
                                            '-t', '2', '-f', wav], text=True, timeout=18)
            self.send_response(200)
            self.send_header('Content-Type','application/json')
            self.end_headers()
            self.wfile.write(json.dumps({'text': text.strip()}).encode())
            return
        assert self.headers['Authorization'] == 'Bearer test-only'
        assert fields['model'] == b'local/model' and fields['language'] == b'zh'
        assert fields['response_format'] == b'json'
        assert fields['file'].startswith(b'RIFF') and fields['file'][44:] == b'\xff\xff\x00\x004\x12'
        body = {'/ok': '{"text":"下一首。","action":"mute"}', '/huge': 'x' * 33000,
                '/object': '{"text":{}}', '/empty': '{"text":""}',
                '/injection': '{"text":"next:0"}'}.get(self.path, 'invalid')
        self.send_response({'/redirect': 307, '/unauthorized': 401}.get(self.path, 200))
        if self.path == '/redirect':
            self.send_header('Location', '/unexpected')
        self.end_headers()
        self.wfile.write(body.encode())


def run(json_jar, *live):
    src = Path(__file__).resolve().parents[1] / 'src'
    with tempfile.TemporaryDirectory() as temp:
        def call(*args):
            subprocess.run(args, check=True, cwd=temp)
        call('javac', '--release', '8', '-encoding', 'UTF-8', '-cp', json_jar, '-d', temp,
             *(src / (name + '.java') for name in ['Command','PlayerState','Transcriber','Server']),
             Path(__file__).resolve().with_name('VoiceTest.java'))
        call('openssl','req','-x509','-newkey','rsa:2048','-nodes','-days','1','-subj','/CN=localhost',
             '-addext','subjectAltName=IP:127.0.0.1','-keyout','key','-out','cert')
        call('keytool','-importcert','-noprompt','-file','cert','-keystore','test.jks','-storepass','fixture')
        context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
        context.load_cert_chain(Path(temp)/'cert',Path(temp)/'key')
        with HTTPServer(('127.0.0.1',0),Handler) as server:
            server.socket = context.wrap_socket(server.socket,server_side=True)
            server.paths = []
            server.live = live
            server.tmp = Path(temp)
            threading.Thread(target=server.serve_forever,daemon=True).start()
            call('java','-Djavax.net.ssl.trustStore=test.jks','-Djavax.net.ssl.trustStorePassword=fixture',
                 '-cp',f'{temp}:{json_jar}','org.inandon.voice.VoiceTest',
                 f'https://127.0.0.1:{server.server_port}/', *live[2:])
            server.shutdown()
            expected = ['/ok','/redirect','/unauthorized','/broken','/huge','/object','/empty','/injection']
            assert server.paths == expected + (['/v1/audio/transcriptions'] if live else [])


if __name__ == '__main__':
    run(*(Path(name).resolve() for name in sys.argv[1:]))
