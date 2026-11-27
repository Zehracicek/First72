# -*- coding: utf-8 -*-
from pathlib import Path
import re

def escape_apostrophes_in_strings(text: str) -> str:
    def repl(match: re.Match[str]) -> str:
        name = match.group(1)
        body = match.group(2)
        # Protect already-escaped apostrophes, then escape bare ones.
        body = body.replace("\\'", "\0")
        body = body.replace("'", "\\'")
        body = body.replace("\0", "\\'")
        return f'<string name="{name}">{body}</string>'

    return re.sub(
        r'<string name="([^"]+)">(.*?)</string>',
        repl,
        text,
        flags=re.DOTALL,
    )


for lang in ("tr", "fr", "es", "de", "ar"):
    path = Path(f"app/src/main/res/values-{lang}/strings.xml")
    original = path.read_text(encoding="utf-8")
    fixed = escape_apostrophes_in_strings(original)
    if fixed != original:
        path.write_text(fixed, encoding="utf-8")
        print(lang, "escaped")
    else:
        print(lang, "unchanged")
