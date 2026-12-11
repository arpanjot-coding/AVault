"""Check README navigation, local links and the former site's static redirects."""
import re
from urllib.parse import unquote, urlsplit
import xml.etree.ElementTree as ET

from build_website import DOCS, LANGUAGES, PRODUCT, ROOT, redirects
from update_readme_languages import language_navigation


def markdown_ids(text):
    explicit = set(re.findall(r'<a\s+id="([^"]+)"', text))
    for heading in re.findall(r"^#{1,6}\s+(.+)$", text, re.MULTILINE):
        slug = re.sub(r"[^\w\- ]", "", heading.lower()).replace(" ", "-")
        explicit.add(slug)
    return explicit


def verify_links(path):
    source = path.read_text(encoding="utf-8")
    prose = re.sub(r"^```.*?^```", "", source, flags=re.DOTALL | re.MULTILINE)
    targets = re.findall(r'\[[^\]]*\]\(([^\s)]+)\)|(?:href|src)="([^"]+)"', prose)
    for markdown, html in targets:
        target = markdown or html
        parsed = urlsplit(target)
        if parsed.scheme or parsed.netloc:
            continue
        destination = path.parent / unquote(parsed.path) if parsed.path else path
        assert destination.is_file() or (
            destination.is_dir() and parsed.path.endswith("/")
        ), f"{path.name}: broken path {target}"
        if parsed.fragment and destination.suffix == ".md":
            ids = markdown_ids(destination.read_text(encoding="utf-8"))
            assert unquote(parsed.fragment) in ids, f"{path.name}: broken anchor {target}"
    return source


def verify_readme(code):
    path = ROOT / "README.md" if code == "en" else ROOT / "translations" / f"README.{code}.md"
    source = verify_links(path)
    navigation = re.search(r"<!-- README_LANGUAGES_START -->(.*?)<!-- README_LANGUAGES_END -->", source, re.DOTALL)
    assert navigation, f"{path.name}: no language navigation"
    assert len(re.findall(r'<a href=', navigation[1])) == len(LANGUAGES) - 1, path.name
    assert language_navigation(code) in source, f"{path.name}: language links out of date"
    for url in (PRODUCT + "#downloads", PRODUCT + "/helper"):
        assert url in source, f"{path.name}: missing {url}"
    assert "docs/SETUP.md" in source, f"{path.name}: missing setup guide"
    assert "shizuku" not in source.lower(), f"{path.name}: obsolete setup"
    if code != "en":
        expected_sections = {
            "features", "get-started", "configuration-reference",
            "encryption-format-and-key-management", "privacy-accurately-described",
            "build-from-source", "troubleshooting",
            "responsible-use-warranty-and-liability", "licensing-notes",
        }
        assert expected_sections <= markdown_ids(source), f"{path.name}: missing sections"
        for detail in ("AVAULT01", "AES/GCM/NoPadding", "AVaultMasterEncryptionKey",
                       "PBKDF2-HMAC-SHA256", "150,000", "GPL-3.0-or-later"):
            assert detail in source, f"{path.name}: missing technical detail {detail}"


def main():
    for code in LANGUAGES:
        verify_readme(code)

    for name in ("SETUP.md", "SUPPORT.md", "configuration.md", "troubleshooting.md"):
        verify_links(DOCS / name)

    pages = dict(redirects())
    assert len(pages) == len(LANGUAGES) + 2, "Check the old guide and 404 routes"
    for path, page in pages.items():
        assert path.read_text(encoding="utf-8") == page, f"Run tools/build_website.py for {path}"
        assert f'<meta http-equiv="refresh" content="0; url={PRODUCT}">' in page, path
        assert f'<link rel="canonical" href="{PRODUCT}">' in page, path
        assert f'<a href="{PRODUCT}">' in page and f'<a href="{PRODUCT}/helper">' in page, path
        assert "<script" not in page.lower(), path
    assert not list(ET.parse(DOCS / "sitemap.xml").getroot()), "Redirects should not be indexed"
    print(f"Verified {len(LANGUAGES)} READMEs and {len(pages)} HumNod redirects.")


if __name__ == "__main__":
    main()
