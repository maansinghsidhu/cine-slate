import os
from pathlib import Path

repo_root = Path(r"D:\App Factory\apps\cine-slate")
fastlane_dir = repo_root / "fastlane" / "metadata" / "android"

# Fix title lengths for id, tr-TR, ar to be <= 30 characters
fixes = {
    "id": "CineSlate: Shot & Clapper",       # 24 chars
    "tr-TR": "CineSlate: Plan & Klapa",      # 23 chars
    "ar": "CineSlate: قائمة اللقطات"             # 22 chars
}

for locale, new_title in fixes.items():
    p = fastlane_dir / locale / "title.txt"
    p.write_text(new_title, encoding="utf-8")
    print(f"Fixed {locale}/title.txt length: {len(new_title)}")

print("Titles fixed!")
