"""Build docs/try-data.js from the Android string catalogs and content lists."""

from __future__ import annotations

import json
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "try-data.js"

GUIDES = [
    ("earthquake", 4),
    ("flood", 4),
    ("fire", 4),
    ("power_outage", 4),
    ("first_72_hours", 4),
]

CHECKLIST = [
    ("chk_b_plan", "before"),
    ("chk_b_water", "before"),
    ("chk_b_food", "before"),
    ("chk_b_meds", "before"),
    ("chk_b_light", "before"),
    ("chk_b_docs", "before"),
    ("chk_d_safe", "during"),
    ("chk_d_comms", "during"),
    ("chk_d_radio", "during"),
    ("chk_d_battery", "during"),
    ("chk_d_water", "during"),
    ("chk_a_injuries", "after"),
    ("chk_a_hazards", "after"),
    ("chk_a_restock", "after"),
    ("chk_a_neighbors", "after"),
    ("chk_a_update_plan", "after"),
]

KIT = [
    ("kit_water_bottles", "water"),
    ("kit_water_purify", "water"),
    ("kit_food_bars", "food"),
    ("kit_canned", "food"),
    ("kit_can_opener", "food"),
    ("kit_first_aid", "first_aid"),
    ("kit_meds", "first_aid"),
    ("kit_masks", "first_aid"),
    ("kit_flashlight", "lighting"),
    ("kit_lantern", "lighting"),
    ("kit_batteries", "lighting"),
    ("kit_radio", "communication"),
    ("kit_power_bank", "communication"),
    ("kit_whistle", "communication"),
    ("kit_clothes", "personal"),
    ("kit_hygiene", "personal"),
    ("kit_cash", "personal"),
    ("kit_docs", "personal"),
]

NEEDS = ["water", "food", "shelter", "health", "communication"]


def load_strings(path: Path) -> dict[str, str]:
    root = ET.parse(path).getroot()
    strings: dict[str, str] = {}
    for node in root.findall("string"):
        name = node.attrib["name"]
        text = "".join(node.itertext())
        text = text.replace("\\'", "'").replace("\\n", "\n")
        strings[name] = text
    return strings


def require(strings: dict[str, str], key: str) -> str:
    if key not in strings:
        raise SystemExit(f"missing string: {key}")
    return strings[key]


def main() -> None:
    en = load_strings(ROOT / "app" / "src" / "main" / "res" / "values" / "strings.xml")
    tr = load_strings(ROOT / "app" / "src" / "main" / "res" / "values-tr" / "strings.xml")

    guides = []
    for guide_id, count in GUIDES:
        guides.append(
            {
                "id": guide_id,
                "title": f"guide_{guide_id}_title",
                "summary": f"guide_{guide_id}_summary",
                "before": [f"guide_{guide_id}_before_{i}" for i in range(1, count + 1)],
                "during": [f"guide_{guide_id}_during_{i}" for i in range(1, count + 1)],
                "after": [f"guide_{guide_id}_after_{i}" for i in range(1, count + 1)],
            }
        )
        for key in [guides[-1]["title"], guides[-1]["summary"], *guides[-1]["before"], *guides[-1]["during"], *guides[-1]["after"]]:
            require(en, key)

    checklist = []
    for item_id, phase in CHECKLIST:
        title = f"checklist_{item_id}_title"
        detail = f"checklist_{item_id}_detail"
        require(en, title)
        require(en, detail)
        checklist.append({"id": item_id, "phase": phase, "title": title, "detail": detail})

    kit = []
    for item_id, category in KIT:
        title = f"kit_{item_id}_title"
        detail = f"kit_{item_id}_detail"
        require(en, title)
        require(en, detail)
        kit.append({"id": item_id, "category": category, "title": title, "detail": detail})

    needs = []
    for need_id in NEEDS:
        title = f"first72_need_{need_id}_title"
        detail = f"first72_need_{need_id}_detail"
        require(en, title)
        require(en, detail)
        needs.append({"id": need_id, "title": title, "detail": detail})

    payload = {
        "en": en,
        "tr": tr,
        "guides": guides,
        "checklist": checklist,
        "kit": kit,
        "needs": needs,
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(
        "window.TRY_DATA = " + json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + ";\n",
        encoding="utf-8",
    )
    print(f"wrote {OUT} ({OUT.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
