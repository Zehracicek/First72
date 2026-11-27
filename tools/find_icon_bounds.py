import re
import sys

p = sys.argv[1] if len(sys.argv) > 1 else r"c:\Users\90536\Desktop\First72\tools\_launcher_shot\uidump.xml"
t = open(p, encoding="utf-8").read()
print("First72 count:", t.count("First72"))
for m in re.finditer(r"<node[^>]*First72[^>]*/?>", t):
    node = m.group(0)
    print(node[:500])
    b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
    if b:
        print("BOUNDS", b.groups())
