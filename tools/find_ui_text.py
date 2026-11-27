import re
import sys

path = sys.argv[1]
t = open(path, encoding="utf-8").read()
for m in re.finditer(
    r'text="([^"]+)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',
    t,
):
    s = m.group(1)
    if any(
        k in s
        for k in (
            "Family",
            "Members",
            "Overview",
            "Plan completeness",
            "Emergency Kit",
            "AI Assistant",
        )
    ):
        print(s, m.group(2), m.group(3), m.group(4), m.group(5))
