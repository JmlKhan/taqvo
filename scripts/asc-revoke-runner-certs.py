#!/usr/bin/env python3
"""Revokes the Apple Development certificates this CI runner created, and only those.

Every TestFlight run starts on a fresh Mac. To sign the archive, Xcode creates a new Apple
Development certificate whose private key lives only in that runner's keychain and is gone when
the job ends. Left alone, they pile up until the account reaches Apple's limit and the archive
fails with "Your account has reached the maximum number of certificates".

So after the archive, this lists the development certificates in the runner's keychains and
revokes, through the App Store Connect API, the ones with the same serial number. A certificate
that is not in this runner's keychain (a developer's own Mac, the cloud-managed distribution
certificate) never matches and is never touched. Revoking a development certificate costs
nothing: no build signed with it ships, and Xcode makes a new one on the next run.

Needs ASC_KEY_ID, ASC_ISSUER_ID and ASC_KEY_PATH, and PyJWT with cryptography. It never fails
the job: a cleanup problem is reported as a warning, not mistaken for a failed build.
"""
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

API = "https://api.appstoreconnect.apple.com/v1"
DEV_NAMES = ("Apple Development", "iPhone Developer")


def warn(message):
    print(f"::warning::{message}")


def runner_serials():
    """Serial numbers of the development certificates in this machine's keychains."""
    from cryptography import x509
    from cryptography.x509.oid import NameOID

    pem = subprocess.run(["security", "find-certificate", "-a", "-p"], capture_output=True, text=True).stdout
    end = "-----END CERTIFICATE-----"
    serials = set()
    for block in pem.split(end):
        if "BEGIN CERTIFICATE" not in block:
            continue
        cert = x509.load_pem_x509_certificate((block.strip() + "\n" + end + "\n").encode())
        names = cert.subject.get_attributes_for_oid(NameOID.COMMON_NAME)
        if names and names[0].value.startswith(DEV_NAMES):
            serials.add(normal(format(cert.serial_number, "X")))
    return serials


def normal(serial):
    return serial.upper().lstrip("0")


def token():
    import jwt

    with open(os.environ["ASC_KEY_PATH"]) as f:
        key = f.read()
    now = int(time.time())
    return jwt.encode(
        {"iss": os.environ["ASC_ISSUER_ID"], "iat": now, "exp": now + 600, "aud": "appstoreconnect-v1"},
        key,
        algorithm="ES256",
        headers={"kid": os.environ["ASC_KEY_ID"], "typ": "JWT"},
    )


def call(method, url, bearer):
    request = urllib.request.Request(url, method=method, headers={"Authorization": f"Bearer {bearer}"})
    with urllib.request.urlopen(request, timeout=30) as response:
        body = response.read()
    return json.loads(body) if body else None


def main():
    for name in ("ASC_KEY_ID", "ASC_ISSUER_ID", "ASC_KEY_PATH"):
        if not os.environ.get(name):
            warn(f"{name} is not set; no runner certificates revoked.")
            return
    if not os.path.isfile(os.environ["ASC_KEY_PATH"]):
        warn("The API key file is gone; no runner certificates revoked.")
        return
    local = runner_serials()
    if not local:
        print("This runner holds no development certificate; nothing to revoke.")
        return
    bearer = token()
    url = f"{API}/certificates?limit=200&fields[certificates]=serialNumber,name,certificateType"
    revoked = 0
    while url:
        page = call("GET", url, bearer)
        for cert in page["data"]:
            attributes = cert["attributes"]
            if normal(attributes.get("serialNumber") or "") in local:
                call("DELETE", f"{API}/certificates/{cert['id']}", bearer)
                revoked += 1
                print(f"Revoked {attributes.get('certificateType')} {attributes.get('name')} ({attributes['serialNumber']})")
        url = page.get("links", {}).get("next")
    if not revoked:
        print("None of this runner's certificates are registered with Apple; nothing to revoke.")


if __name__ == "__main__":
    try:
        main()
    except urllib.error.HTTPError as e:
        warn(f"App Store Connect answered {e.code} while revoking runner certificates: {e.read()[:300]!r}")
    except Exception as e:  # a cleanup step must not turn a good build red
        warn(f"Could not revoke this runner's certificates: {e}")
    sys.exit(0)
