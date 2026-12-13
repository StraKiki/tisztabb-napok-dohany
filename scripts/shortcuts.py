"""Az ikon hosszú lenyomására megjelenő gyorsműveletek (SOS, +1, tiszta nap). A CI futtatja a Capacitor-projekt létrehozása után."""
import json, pathlib, re
root = pathlib.Path(__file__).resolve().parent.parent
app = root / 'android' / 'app' / 'src' / 'main'
pkg = json.loads((root / 'capacitor.config.json').read_text())['appId']
L = json.loads((root / 'scripts' / 'shortcut_labels.json').read_text(encoding='utf-8'))
def esc(s): return s.replace('&', '&amp;').replace('<', '&lt;').replace("'", "\\'").replace('"', '\\"')
for lg, d in L.items():
    v = app / 'res' / ('values' if lg == 'en' else 'values-' + lg); v.mkdir(parents=True, exist_ok=True)
    (v / 'shortcut_strings.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n' + ''.join(
        f'    <string name="sc_{k}_s">{esc(s)}</string>\n    <string name="sc_{k}_l">{esc(l)}</string>\n' for k, (s, l) in d.items()) + '</resources>\n', encoding='utf-8')
ITEMS = [('sos', 'ic_sc_sos'), ('plus', 'ic_sc_plus'), ('clean', 'ic_sc_leaf')]
x = '<?xml version="1.0" encoding="utf-8"?>\n<shortcuts xmlns:android="http://schemas.android.com/apk/res/android">\n'
for k, ic in ITEMS:
    x += f'''    <shortcut android:shortcutId="sc_{k}" android:enabled="true" android:icon="@drawable/{ic}" android:shortcutShortLabel="@string/sc_{k}_s" android:shortcutLongLabel="@string/sc_{k}_l">
        <intent android:action="android.intent.action.VIEW" android:targetPackage="{pkg}" android:targetClass="{pkg}.MainActivity">
            <extra android:name="cd_sc" android:value="{k}" />
        </intent>
    </shortcut>
'''
x += '</shortcuts>\n'
(app / 'res' / 'xml').mkdir(parents=True, exist_ok=True); (app / 'res' / 'xml' / 'shortcuts.xml').write_text(x, encoding='utf-8')
man = app / 'AndroidManifest.xml'; m = man.read_text()
if 'android.app.shortcuts' not in m:
    i = m.index('.MainActivity'); j = m.index('</activity>', i)
    m = m[:j] + '    <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />\n        ' + m[j:]
    man.write_text(m)
print('shortcuts ok:', pkg, sorted(L))
