# -*- coding: utf-8 -*-
from pathlib import Path
import re

en = Path("app/src/main/res/values/strings.xml").read_text(encoding="utf-8")
keys = set(re.findall(r'<string name="((?:sos_|emergency_country_|settings_emergency_|settings_custom_emergency|settings_save_emergency)[^"]*)"', en))
print("need", len(keys))
for lang in ("tr", "es", "fr", "de", "ar"):
    text = Path(f"app/src/main/res/values-{lang}/strings.xml").read_text(encoding="utf-8")
    present = set(re.findall(r'<string name="([^"]+)"', text))
    missing = sorted(keys - present)
    print(f"values-{lang} missing {len(missing)}", missing)
