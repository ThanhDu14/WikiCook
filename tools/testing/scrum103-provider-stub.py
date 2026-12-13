"""Local-only deterministic Gemini-shaped stub for SCRUM-103 fault execution.
Never use as a live-provider result. Logs counts/modes only, never headers or prompt text.
"""
import json, re, time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
state = {'mode': 'valid', 'generateCalls': 0, 'embeddingCalls': 0}
class Handler(BaseHTTPRequestHandler):
    def log_message(self, *args): pass
    def answer(self, code, body):
        data = json.dumps(body).encode()
        self.send_response(code); self.send_header('Content-Type', 'application/json'); self.end_headers()
        try: self.wfile.write(data)
        except (BrokenPipeError, ConnectionResetError): pass
    def do_GET(self): self.answer(200, state)
    def do_POST(self):
        if self.headers.get('Transfer-Encoding', '').lower() == 'chunked':
            chunks=[]
            while True:
                size=int(self.rfile.readline().split(b';',1)[0].strip(),16)
                if size == 0:
                    while self.rfile.readline().strip(): pass
                    break
                chunks.append(self.rfile.read(size)); self.rfile.read(2)
            raw=b''.join(chunks)
        else:
            raw=self.rfile.read(int(self.headers.get('Content-Length', 0)))
        body = json.loads(raw or b'{}')
        if self.path == '/control':
            state.update(mode=body['mode'], forbiddenId=body.get('forbiddenId'), generateCalls=0, embeddingCalls=0)
            self.answer(200, state); return
        if 'embedContent' in self.path or 'batchEmbedContents' in self.path:
            state['embeddingCalls'] += 1
            vector = {'values': [1.0] + [0.0] * 767}
            self.answer(200, {'embeddings': [vector] * len(body['requests'])} if 'requests' in body else {'embedding': vector}); return
        state['generateCalls'] += 1
        mode = state['mode']
        if mode == 'error': self.answer(503, {'error': {'message': 'Controlled local failure'}}); return
        if mode == 'timeout': time.sleep(65)
        prompt = body.get('contents', [{}])[0].get('parts', [{}])[0].get('text', '')
        slots = re.findall(r'^(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY|SUNDAY) \| (BREAKFAST|LUNCH|DINNER)$', prompt, re.M)
        candidates = re.findall(r'^(\d+) \| [^\n]+? \| (BREAKFAST(?:, ?LUNCH)?(?:, ?DINNER)?|LUNCH(?:, ?DINNER)?|DINNER) \|', prompt, re.M)
        state['slotCount'] = len(slots)
        state['candidateCount'] = len(candidates)
        state['candidateIds'] = [int(i) for i,_ in candidates]
        used=set(); picks=[]
        for day, meal in slots:
            recipe = next((int(i) for i, meals in candidates if meal in meals and int(i) not in used), None)
            if recipe is not None: used.add(recipe); picks.append({'day': day, 'meal': meal, 'recipeId': recipe})
        if mode == 'mixed' and picks:
            picks = [picks[0]] + [{**p, 'recipeId': (state['forbiddenId'] if i == 2 and state.get('forbiddenId') else 99999999)} for i,p in enumerate(picks[1:],1)]
        text = 'malformed controlled response' if mode == 'invalid' else json.dumps({'slots': picks})
        self.answer(200, {'candidates': [{'content': {'parts': [{'text': text}]}}], 'modelVersion': 'scrum103-local-stub'})
if __name__ == '__main__': ThreadingHTTPServer(('0.0.0.0', 9000), Handler).serve_forever()
