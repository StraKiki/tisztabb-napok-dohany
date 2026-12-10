"""Beépíti a kezdőképernyő-widgetet a Capacitor által generált Android-projektbe."""
import shutil, pathlib, re
root = pathlib.Path(__file__).resolve().parent.parent
app = root / 'android' / 'app' / 'src' / 'main'
java = app / 'java' / 'app' / 'tisztabbnapok' / 'dohany'
java.mkdir(parents=True, exist_ok=True)
for f in (root / 'native' / 'java').glob('*.java'):
    shutil.copy(f, java / f.name)
for f in (root / 'native' / 'res').rglob('*'):
    if f.is_file():
        dst = app / 'res' / f.relative_to(root / 'native' / 'res')
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy(f, dst)
man = app / 'AndroidManifest.xml'
m = man.read_text()
if 'PottyWidget' not in m:
    rec = '''        <receiver android:name=".PottyWidget" android:exported="false" android:label="Tisztább napok – Dohány">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/widget_potty_info" />
        </receiver>
    </application>'''
    m = m.replace('    </application>', rec, 1)
    man.write_text(m)
print('widget ok:', sorted(p.name for p in java.iterdir()))
