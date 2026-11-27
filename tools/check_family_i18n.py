from pathlib import Path
import re

root = Path(r"c:\Users\90536\Desktop\First72\app\src\main\res")
en = set(
    re.findall(
        r'name="(family_[^"]+|home_link_family_subtitle)"',
        (root / "values/strings.xml").read_text(encoding="utf-8"),
    )
)
need = [
    k
    for k in sorted(en)
    if k.startswith(
        (
            "family_section_",
            "family_overview_",
            "family_rel_",
            "family_meeting_",
            "family_comms_",
            "family_member_",
            "family_members_",
            "family_add_",
            "family_edit_member",
            "family_delete_",
            "family_status_",
            "family_privacy_",
            "family_no_",
            "family_notes_",
        )
    )
    or k
    in (
        "family_add_member",
        "family_notes_label",
        "home_link_family_subtitle",
        "family_screen_subtitle",
    )
]
print("need", len(need))
for loc in ["values-tr", "values-es", "values-fr", "values-de", "values-ar"]:
    keys = set(
        re.findall(
            r'name="([^"]+)"',
            (root / loc / "strings.xml").read_text(encoding="utf-8"),
        )
    )
    missing = [k for k in need if k not in keys]
    print(loc, "missing", len(missing), missing[:8])
