import os
from pathlib import Path

# We will generate native translations for all 12 languages
# Let's write the complete generator script.

script_code = '''import os
from pathlib import Path
import xml.etree.ElementTree as ET

repo_root = Path(r"D:\App Factory\apps\cine-slate")
base_xml_path = repo_root / "app" / "src" / "main" / "res" / "values" / "strings.xml"

tree = ET.parse(base_xml_path)
root = tree.getroot()

base_keys = {}
for elem in root.findall("string"):
    name = elem.get("name")
    text = elem.text or ""
    fmt = elem.get("formatted")
    base_keys[name] = {"text": text, "formatted": fmt}

print(f"Loaded {len(base_keys)} base keys.")
'''

print("Helper ready")
