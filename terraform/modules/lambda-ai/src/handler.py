"""wikicook-ai-fn: proxy from wikicook-app (ECS) to the Gemini API.

Event (lambda:Invoke from the app, IAM-authenticated):
    {"path": "/models/gemini-3.5-flash-lite:generateContent", "body": {...}, "timeoutSeconds": 60}
Reply:
    {"status": 200, "body": {...Gemini JSON...}}            on any HTTP answer from Gemini
    {"status": 400|504, "error": "..."}                       on a refused path or a network failure

Only generateContent / embedContent / batchEmbedContents are forwarded; the API key never leaves this function.
"""

import json
import os
import re
import urllib.error
import urllib.request

import boto3

BASE_URL = os.environ.get("GEMINI_BASE_URL", "https://generativelanguage.googleapis.com/v1beta")
SECRET_ARN = os.environ["GEMINI_SECRET_ARN"]
SECRET_KEY = os.environ.get("GEMINI_SECRET_KEY", "WIKICOOK_AI_API_KEY")
ALLOWED_PATH = re.compile(r"^/models/[A-Za-z0-9.\-]+:(generateContent|embedContent|batchEmbedContents)$")

_secrets = boto3.client("secretsmanager")
_api_key = None


def _key():
    global _api_key
    if _api_key is None:
        value = json.loads(_secrets.get_secret_value(SecretId=SECRET_ARN)["SecretString"]).get(SECRET_KEY, "")
        if not value:
            raise RuntimeError(f"{SECRET_KEY} is empty in the Gemini secret")
        _api_key = value
    return _api_key


def handler(event, context):
    path = event.get("path", "")
    if not ALLOWED_PATH.match(path):
        return {"status": 400, "error": "path not allowed"}

    remaining = context.get_remaining_time_in_millis() / 1000 - 2
    timeout = max(1.0, min(float(event.get("timeoutSeconds", 60)), remaining))

    request = urllib.request.Request(
        BASE_URL + path,
        data=json.dumps(event.get("body", {})).encode("utf-8"),
        headers={"Content-Type": "application/json", "x-goog-api-key": _key()},
        method="POST",
    )
    try:
        with urllib.request.urlopen(request, timeout=timeout) as response:
            return {"status": response.status, "body": json.loads(response.read())}
    except urllib.error.HTTPError as error:
        raw = error.read()
        try:
            body = json.loads(raw)
        except ValueError:
            body = {"message": raw.decode("utf-8", "replace")[:500]}
        return {"status": error.code, "body": body}
    except (urllib.error.URLError, TimeoutError) as error:
        return {"status": 504, "error": f"gemini unreachable: {error}"}
