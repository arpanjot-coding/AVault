"""Maintain old GitHub Pages addresses. The product site now lives on HumNod."""
from html import escape
import json
from pathlib import Path
from string import Template

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
PRODUCT = "https://www.humnod.com/products/avault"
LANGUAGES = json.loads((ROOT / "tools/site-languages.json").read_text(encoding="utf-8"))


def redirects():
    template = Template((ROOT / "tools/site-template.html").read_text(encoding="utf-8"))
    for code, locale in LANGUAGES.items():
        # Only the native download label is used from the archived site copy.
        catalog = json.loads((DOCS / "locales" / f"{code}.json").read_text(encoding="utf-8"))
        page = template.substitute(
            lang=code, direction=locale["direction"], product=PRODUCT,
            download_label=escape(catalog["s023"]),
        )
        if code == "en":
            for path in ("index.html", "404.html", "guides/android-call-recording/index.html"):
                yield DOCS / path, page
        else:
            yield DOCS / code / "index.html", page


if __name__ == "__main__":
    for path, page in redirects():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(page, encoding="utf-8", newline="\n")
