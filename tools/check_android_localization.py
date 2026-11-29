"""Validate complete Android catalogs for the website's 20 supported languages."""
from collections import Counter
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
QUALIFIERS = {
    "es": "es", "fr": "fr", "it": "it", "de": "de", "ar": "ar",
    "zh": "zh-rCN", "th": "th", "tl": "b+fil", "vi": "vi", "ru": "ru",
    "ja": "ja", "hi": "hi", "pt": "pt-rBR", "id": "in", "ko": "ko",
    "tr": "tr", "bn": "bn", "ur": "ur", "fa": "fa",
}
TOKENS = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]")


def catalog(directory):
    result = {}
    for path in sorted(directory.glob("*.xml")):
        for node in ET.parse(path).getroot():
            if node.tag != "string" or node.get("translatable") == "false":
                continue
            name = node.attrib["name"]
            if name in result:
                raise ValueError(f"Duplicate {directory.name}/{name}")
            result[name] = "".join(node.itertext())
    return result


def main():
    source = catalog(RES / "values")
    errors = []
    for language, qualifier in QUALIFIERS.items():
        translated = catalog(RES / f"values-{qualifier}")
        missing = source.keys() - translated.keys()
        if missing:
            errors.append(f"{language}: {len(missing)} missing keys: {', '.join(sorted(missing)[:8])}")
        for name in source.keys() & translated.keys():
            value = translated[name]
            if not value.strip():
                errors.append(f"{language}/{name}: empty translation")
            if Counter(TOKENS.findall(source[name])) != Counter(TOKENS.findall(value)):
                errors.append(f"{language}/{name}: format arguments changed")
            if len(source[name]) > 55 and value == source[name]:
                errors.append(f"{language}/{name}: English sentence copied unchanged")
        print(f"{language}: {len(source.keys() & translated.keys())}/{len(source)} translated strings")
    if errors:
        raise SystemExit("\n".join(errors))
    print(f"PASS: English + 19 complete translations, {len(source)} strings each")


if __name__ == "__main__":
    main()
