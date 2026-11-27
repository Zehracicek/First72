# -*- coding: utf-8 -*-
from pathlib import Path
import re

translations = {
    "tr": {
        "sos_dialer_missing_title": "Telefon çevirici yok",
        "sos_dialer_missing_body": "First72 bu numara için bir telefon çevirici açamadı. Bir Telefon/Çevirici uygulaması yükleyin veya etkinleştirin, sonra tekrar deneyin. First72 kendisi arama yapmaz.",
    },
    "es": {
        "sos_dialer_missing_title": "No hay marcador",
        "sos_dialer_missing_body": "First72 no pudo abrir un marcador para este número. Instale o active una app de Teléfono/Marcador e inténtelo de nuevo. First72 no realiza llamadas.",
    },
    "fr": {
        "sos_dialer_missing_title": "Pas de composeur",
        "sos_dialer_missing_body": "First72 n\\'a pas pu ouvrir un composeur pour ce numéro. Installez ou activez une appli Téléphone/Composeur, puis réessayez. First72 ne passe pas d\\'appels.",
    },
    "de": {
        "sos_dialer_missing_title": "Keine Wählhilfe",
        "sos_dialer_missing_body": "First72 konnte keine Wählhilfe für diese Nummer öffnen. Installieren oder aktivieren Sie eine Telefon-/Wähl-App und versuchen Sie es erneut. First72 tätigt keine Anrufe.",
    },
    "ar": {
        "sos_dialer_missing_title": "لا يوجد تطبيق اتصال",
        "sos_dialer_missing_body": "تعذّر على First72 فتح تطبيق اتصال لهذا الرقم. ثبّت أو فعّل تطبيق هاتف/اتصال ثم أعد المحاولة. First72 لا يُجري المكالمات بنفسه.",
    },
}


def esc(s: str) -> str:
    return s.replace("&", "&amp;")


for lang, mapping in translations.items():
    path = Path(f"app/src/main/res/values-{lang}/strings.xml")
    text = path.read_text(encoding="utf-8")
    block = []
    for key, value in mapping.items():
        pattern = rf'<string name="{key}">.*?</string>'
        replacement = f'<string name="{key}">{esc(value)}</string>'
        if re.search(pattern, text, flags=re.DOTALL):
            text = re.sub(pattern, replacement, text, flags=re.DOTALL)
        else:
            block.append(f"    {replacement}")
    if block:
        insert = "\n".join(block) + "\n"
        marker = '<string name="sos_needs_custom_body">'
        if marker in text:
            # insert after needs_custom_body line
            text = re.sub(
                rf'(<string name="sos_needs_custom_body">.*?</string>\n)',
                r"\1" + insert,
                text,
                count=1,
                flags=re.DOTALL,
            )
        else:
            text = text.replace("</resources>", insert + "</resources>")
    path.write_text(text, encoding="utf-8")
    print(lang, "ok")
