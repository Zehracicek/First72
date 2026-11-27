from pathlib import Path
import re

path = Path(r"c:\Users\90536\Desktop\First72\app\src\main\res\values-fr\strings.xml")
text = path.read_text(encoding="utf-8")


def fix(match: re.Match[str]) -> str:
    name = match.group(1)
    body = match.group(2)
    body = body.replace("\\'", "'")
    body = body.replace("'", "\\'")
    return f'<string name="{name}">{body}</string>'


text2 = re.sub(
    r'<string name="(family_[^"]+|home_link_family_subtitle)">(.*?)</string>',
    fix,
    text,
)
path.write_text(text2, encoding="utf-8")
print("fixed")
for line in path.read_text(encoding="utf-8").splitlines():
    if "family_overview_honesty" in line or "family_meeting_label" in line:
        print(line)
