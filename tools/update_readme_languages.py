"""Update the shared language navigation in the English and translated READMEs."""
from html import escape
import json
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
LANGUAGES = json.loads((ROOT / "tools/site-languages.json").read_text(encoding="utf-8"))
START = "<!-- README_LANGUAGES_START -->"
END = "<!-- README_LANGUAGES_END -->"
PATTERN = re.compile(re.escape(START) + r".*?" + re.escape(END), re.DOTALL)


def readme_path(code):
    return ROOT / "README.md" if code == "en" else ROOT / "translations" / f"README.{code}.md"


def language_navigation(current):
    links = []
    for code, language in LANGUAGES.items():
        label = f'<bdi>{escape(language["name"])}</bdi>'
        if code == current:
            links.append(f"<strong>{label}</strong>")
            continue
        if current == "en":
            target = f"translations/README.{code}.md"
        elif code == "en":
            target = "../README.md"
        else:
            target = f"README.{code}.md"
        links.append(f'<a href="{target}" lang="{code}">{label}</a>')
    return START + '\n<p align="center">\n  ' + " ·\n  ".join(links) + "\n</p>\n" + END


def main():
    missing = [str(readme_path(code).relative_to(ROOT)) for code in LANGUAGES if not readme_path(code).is_file()]
    if missing:
        raise ValueError("Missing README translations: " + ", ".join(missing))
    pending_updates = {}
    for code in LANGUAGES:
        path = readme_path(code)
        source = path.read_text(encoding="utf-8")
        if len(PATTERN.findall(source)) != 1:
            raise ValueError(f"{path.name}: expected one pair of language navigation markers")
        updated = PATTERN.sub(lambda _: language_navigation(code), source)
        if updated != source:
            pending_updates[path] = updated
    if "--check" in sys.argv and pending_updates:
        raise ValueError("Outdated language navigation: " + ", ".join(path.name for path in pending_updates))
    for path, updated in pending_updates.items():
        path.write_text(updated, encoding="utf-8")
    print(f'Checked {len(LANGUAGES)} READMEs.' if "--check" in sys.argv else f'Updated language links in {len(LANGUAGES)} READMEs.')


if __name__ == "__main__":
    main()
