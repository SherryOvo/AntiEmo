import re
import sys
from pathlib import Path

def main():
    apk_path = Path(sys.argv[1] if len(sys.argv) > 1 else "app-release.apk.1")
    if not apk_path.exists():
        print(f"ERROR: file not found: {apk_path}")
        sys.exit(1)

    data = apk_path.read_bytes()

    # Extract URL-like strings (best-effort): scan ASCII/UTF-8-ish sequences
    # We intentionally do not decode whole file (huge). Regex works on bytes.
    url_re = re.compile(rb"https?://[^\x00\s\"\']{5,200}")
    host_re = re.compile(rb"(?:[a-zA-Z0-9-]+\.)+(?:com|cn|net|org|ai|io)(?::\d{2,5})?")

    urls = url_re.findall(data)
    hosts = host_re.findall(data)

    def norm_list(items):
        out = []
        seen = set()
        for b in items:
            try:
                s = b.decode("utf-8", "ignore")
            except Exception:
                continue
            s = s.strip()
            if not s:
                continue
            if s in seen:
                continue
            seen.add(s)
            out.append(s)
        return out

    urls = norm_list(urls)
    hosts = norm_list(hosts)

    print(f"APK: {apk_path}")
    print(f"Found URL-like strings: {len(urls)}")
    for u in urls[:400]:
        print(u)

    print("\n--- Filtered interesting hosts (dashscope/aliyun/openai/qwen) ---")
    interesting = [h for h in hosts if any(k in h.lower() for k in ["dashscope", "aliyun", "aliyuncs", "openai", "qwen"]) ]
    for h in interesting:
        print(h)

    print("\n--- All hosts (first 400) ---")
    for h in hosts[:400]:
        print(h)

if __name__ == "__main__":
    main()



