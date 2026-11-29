"""Verify website translations and the GitHub README language navigation."""
from html.parser import HTMLParser
import json
from pathlib import Path
import re
from urllib.parse import unquote, urljoin, urlsplit
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
BASE = "https://arpanjot-coding.github.io/AVault/"
LANGUAGES = json.loads((ROOT / "tools/site-languages.json").read_text(encoding="utf-8"))


class Page(HTMLParser):
    def __init__(self, source):
        super().__init__()
        self.elements = []
        self.schemas = []
        self.in_schema = False
        self.feed(source)

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        self.elements.append((tag, attrs))
        if tag == "script":
            self.in_schema = attrs.get("type") == "application/ld+json"

    def handle_endtag(self, tag):
        if tag == "script":
            self.in_schema = False

    def handle_data(self, data):
        if self.in_schema:
            self.schemas.append(json.loads(data))

    def find(self, tag, **attrs):
        return [
            value for name, value in self.elements
            if name == tag and all(value.get(key) == expected for key, expected in attrs.items())
        ]


def homepage(code):
    return BASE + (f"{code}/" if code != "en" else "")


def local_website_path(url):
    relative = urlsplit(url).path.removeprefix("/AVault/")
    path = DOCS / unquote(relative)
    return path / "index.html" if path.is_dir() else path


def markdown_ids(text):
    explicit = set(re.findall(r'<a\s+id="([^"]+)"', text))
    for heading in re.findall(r"^#{1,6}\s+(.+)$", text, re.MULTILINE):
        slug = re.sub(r"[^\w\- ]", "", heading.lower()).replace(" ", "-")
        explicit.add(slug)
    return explicit


def verify_readme(code):
    path = ROOT / "README.md" if code == "en" else ROOT / "translations" / f"README.{code}.md"
    source = path.read_text(encoding="utf-8")
    prose = re.sub(r"^```.*?^```", "", source, flags=re.DOTALL | re.MULTILINE)
    targets = re.findall(r'\[[^\]]*\]\(([^\s)]+)\)|(?:href|src)="([^"]+)"', prose)
    for markdown, html in targets:
        target = markdown or html
        parsed = urlsplit(target)
        if parsed.scheme or parsed.netloc:
            continue
        destination = path.parent / unquote(parsed.path) if parsed.path else path
        assert destination.is_file(), f"{path.name}: broken path {target}"
        if parsed.fragment and destination.suffix == ".md":
            ids = markdown_ids(destination.read_text(encoding="utf-8"))
            assert unquote(parsed.fragment) in ids, f"{path.name}: broken anchor {target}"
    navigation = re.search(r"<!-- README_LANGUAGES_START -->(.*?)<!-- README_LANGUAGES_END -->", source, re.DOTALL)
    assert navigation, f"{path.name}: no language navigation"
    assert len(re.findall(r'<a href=', navigation[1])) == len(LANGUAGES) - 1, path.name
    assert f'href="{homepage(code)}"' in source, f"{path.name}: no matching website"
    if code != "en":
        expected_sections = {
            "features", "get-started", "configuration-reference", "how-the-application-works",
            "encryption-format-and-key-management", "privacy-accurately-described",
            "build-from-source", "troubleshooting", "validation-and-compatibility",
            "website-and-product-images", "responsible-use-warranty-and-liability", "licensing-notes",
        }
        assert expected_sections <= markdown_ids(source), f"{path.name}: missing sections"
        for detail in ("AVAULT01", "AES/GCM/NoPadding", "AVaultMasterEncryptionKey",
                       "PBKDF2-HMAC-SHA256", "150,000", "GPL-3.0-or-later"):
            assert detail in source, f"{path.name}: missing technical detail {detail}"


def main():
    expected_alternates = {
        ("zh-Hans" if code == "zh" else code): homepage(code) for code in LANGUAGES
    }
    expected_alternates["x-default"] = BASE
    english = json.loads((DOCS / "locales/en.json").read_text(encoding="utf-8"))
    for code, language in LANGUAGES.items():
        translated = json.loads((DOCS / "locales" / f"{code}.json").read_text(encoding="utf-8"))
        assert translated.keys() == english.keys(), f"{code}: wrong translation keys"
        assert all(isinstance(value, str) and value.strip() for value in translated.values()), code
        url = homepage(code)
        path = local_website_path(url)
        page = Page(path.read_text(encoding="utf-8"))
        assert page.find("html")[0] == {"lang": code, "dir": language["direction"]}, code
        assert len(page.find("h1")) == len(page.find("title")) == 1, code
        assert page.find("link", rel="canonical") == [{"rel": "canonical", "href": url}], code
        alternates = {link["hreflang"]: link["href"] for link in page.find("link", rel="alternate")}
        assert alternates == expected_alternates, code
        assert "noindex" not in page.find("meta", name="robots")[0]["content"], code
        choices = [link for link in page.find("a") if "hreflang" in link and link.get("dir") == "auto"]
        assert len(choices) == len(LANGUAGES), f"{code}: language picker"
        assert len([link for link in choices if link.get("aria-current") == "page"]) == 1, code
        schema = {item["@type"]: item for item in page.schemas[0]["@graph"]}
        assert schema["WebPage"]["url"] == url, code
        for tag, attrs in page.elements:
            for key in ("src", "href"):
                if key not in attrs:
                    continue
                destination = urljoin(url, attrs[key])
                if destination.startswith(BASE):
                    assert local_website_path(destination).is_file(), f"{code}: {destination}"
        if code != "en":
            readme_url = f"https://github.com/arpanjot-coding/AVault/blob/main/translations/README.{code}.md#get-started"
            assert page.find("a", href=readme_url), f"{code}: no localized setup link"
        verify_readme(code)

    ns = {"s": "http://www.sitemaps.org/schemas/sitemap/0.9", "x": "http://www.w3.org/1999/xhtml"}
    entries = ET.parse(DOCS / "sitemap.xml").getroot()
    entries = {item.find("s:loc", ns).text: item for item in entries}
    assert set(entries) == {*(homepage(code) for code in LANGUAGES), BASE + "guides/android-call-recording/"}
    for code in LANGUAGES:
        alternate = {link.get("hreflang"): link.get("href") for link in entries[homepage(code)].findall("x:link", ns)}
        assert alternate == expected_alternates, f"{code}: sitemap alternates"
    print(f"Verified {len(LANGUAGES)} website languages and {len(LANGUAGES)} READMEs, including links, anchors, metadata and sitemap.")


if __name__ == "__main__":
    main()
