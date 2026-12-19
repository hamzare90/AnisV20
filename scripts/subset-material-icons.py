#!/usr/bin/env python3
"""Keep the upstream Material Icons Extended class files this app actually imports."""
import hashlib
import io
from pathlib import Path
import re
import sys
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

root = Path(__file__).resolve().parent.parent
source = Path(sys.argv[1]).read_bytes()
expected = 'f1d65c63eb202563f89e5c5ca1794d057e1f423740d850f25e5904102ed2c1e4'
if hashlib.sha256(source).hexdigest() != expected:
    raise SystemExit('Expected the official AndroidX Material Icons Extended Android 1.7.0 AAR')
pattern = re.compile(r'^import (androidx\.compose\.material\.icons\.(?:automirrored\.)?(?:filled|outlined|rounded|sharp|twotone)\.[A-Za-z0-9_]+)', re.M)
needed = {name.replace('.', '/') + 'Kt.class' for p in (root / 'app/src').rglob('*.kt')
          for name in pattern.findall(p.read_text(encoding='utf-8'))}
with ZipFile(io.BytesIO(source)) as aar:
    with ZipFile(io.BytesIO(aar.read('classes.jar'))) as jar:
        names = set(jar.namelist())
        kept = (names & needed) | {name for name in names if name.endswith('.kotlin_module') or name.startswith('META-INF/') and not name.endswith('/')}
        dest = root / 'app/libs/anis-material-icons-extended-1.7.0.jar'
        with ZipFile(dest, 'w', compression=ZIP_DEFLATED) as out:
            for name in sorted(kept):
                out.writestr(ZipInfo(name), jar.read(name), compress_type=ZIP_DEFLATED)
        print(f'Kept {len(needed & kept)} Extended icon classes; remaining imports are provided by Material Icons Core.')
