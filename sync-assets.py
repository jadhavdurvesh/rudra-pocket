"""Copies the phone page and its font from the RUDRA DRISHTI tree into this app's assets.
Run it after changing web/pocket/index.html:  python sync-assets.py"""
import shutil
from pathlib import Path

here = Path(__file__).resolve().parent
web = here.parent / "web"
dst = here / "app" / "src" / "main" / "assets"
dst.mkdir(parents=True, exist_ok=True)
shutil.copy(web / "pocket" / "index.html", dst / "index.html")
shutil.copy(web / "fonts" / "yatra-one-latin-400-normal.woff2", dst / "yatra.woff2")
print("assets updated in", dst)
