#!/usr/bin/env python3
"""The App Store Connect API calls the TestFlight workflow makes, with the key it already has.

    asc.py next-build <bundle-id> <plist-build>
        Prints the build number (CFBundleVersion) for this upload: one more than the highest
        build App Store Connect already holds for the app, or <plist-build> when it holds none.
        App Store Connect refuses a build number it has seen, and only finds out after a
        twenty-minute archive, so the number is settled before the archive starts. Exits non-zero
        when it cannot ask: a guess would only fail at the end of the run.

    asc.py revoke-runner-certs
        Revokes the Apple Development certificates this CI runner created, and only those.
        Every run starts on a fresh Mac. To sign the archive, Xcode creates a new development
        certificate whose private key lives only in that runner's keychain and is gone when the
        job ends; left alone they pile up until the account reaches Apple's limit and the archive
        fails with "Your account has reached the maximum number of certificates". So this lists
        the development certificates in the runner's keychains and revokes the ones with the same
        serial number. A certificate that is not in this runner's keychain (a developer's own Mac,
        the cloud-managed distribution certificate) never matches and is never touched. Never
        fails the job: a cleanup problem is a warning, not a failed build.

Needs ASC_KEY_ID, ASC_ISSUER_ID and ASC_KEY_PATH, and PyJWT with cryptography.
"""
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

API = "https://api.appstoreconnect.apple.com/v1"
DEV_NAMES = ("Apple Development", "iPhone Developer")


def warn(message):
    print(f"::warning::{message}", file=sys.stderr)


def require_key():
    for name in ("ASC_KEY_ID", "ASC_ISSUER_ID", "ASC_KEY_PATH"):
        if not os.environ.get(name):
            raise RuntimeError(f"{name} is not set")
    if not os.path.isfile(os.environ["ASC_KEY_PATH"]):
        raise RuntimeError("the API key file is missing")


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


# --- next-build -------------------------------------------------------------------------------

def next_build(bundle_id, plist_build):
    require_key()
    bearer = token()
    query = urllib.parse.urlencode({"filter[bundleId]": bundle_id, "fields[apps]": "bundleId"})
    apps = [a for a in call("GET", f"{API}/apps?{query}", bearer)["data"] if a["attributes"]["bundleId"] == bundle_id]
    if not apps:
        raise RuntimeError(f"App Store Connect has no app with bundle id {bundle_id}")
    # The 200 most recent uploads, whatever their version: build numbers only grow, so the
    # highest of these is the highest there is.
    query = urllib.parse.urlencode({
        "filter[app]": apps[0]["id"], "sort": "-uploadedDate", "limit": "200", "fields[builds]": "version",
    })
    seen = [b["attributes"]["version"] for b in call("GET", f"{API}/builds?{query}", bearer)["data"]]
    highest = max((int(v) for v in seen if v and v.isdigit()), default=0)
    chosen = highest + 1 if highest else plist_build
    print(f"Highest uploaded build: {highest or 'none'}; Info.plist says {plist_build}; using {chosen}.", file=sys.stderr)
    print(chosen)


# --- revoke-runner-certs ----------------------------------------------------------------------

def normal(serial):
    return serial.upper().lstrip("0")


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


def revoke_runner_certs():
    require_key()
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


def main(argv):
    command = argv[1] if len(argv) > 1 else ""
    if command == "next-build" and len(argv) == 4 and argv[3].isdigit():
        try:
            next_build(argv[2], int(argv[3]))
        except urllib.error.HTTPError as e:
            sys.exit(f"App Store Connect answered {e.code}: {e.read()[:300]!r}")
        except Exception as e:
            sys.exit(f"Could not work out the next build number: {e}")
    elif command == "revoke-runner-certs" and len(argv) == 2:
        try:
            revoke_runner_certs()
        except urllib.error.HTTPError as e:
            warn(f"App Store Connect answered {e.code} while revoking runner certificates: {e.read()[:300]!r}")
        except Exception as e:  # a cleanup step must not turn a good build red
            warn(f"Could not revoke this runner's certificates: {e}")
    else:
        sys.exit("usage: asc.py next-build <bundle-id> <plist-build> | asc.py revoke-runner-certs")


if __name__ == "__main__":
    main(sys.argv)
