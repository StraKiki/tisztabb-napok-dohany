"""Localized launcher names: writes res/values-xx/strings.xml (English is the default from capacitor.config.json)."""
import pathlib
NAMES={'en': 'Clearer Days – Smoking', 'hu': 'Tisztább napok – Dohány', 'nl': 'Heldere Dagen – Roken', 'de': 'Klarere Tage – Rauchen', 'es': 'Días más claros – Tabaco', 'fr': 'Des jours plus clairs – Tabac', 'pl': 'Jaśniejsze dni – Palenie'}
res=pathlib.Path(__file__).resolve().parent.parent/'android'/'app'/'src'/'main'/'res'
for lg,name in NAMES.items():
    if lg=='en': continue
    d=res/('values-'+lg);d.mkdir(parents=True,exist_ok=True)
    (d/'strings.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <string name="app_name">%s</string>\n    <string name="title_activity_main">%s</string>\n</resources>\n'%(name,name),encoding='utf-8')
print('app names:',sorted(NAMES))
