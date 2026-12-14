"""Play In-App Review könyvtár hozzáadása a Capacitor-projekthez. A CI futtatja."""
import pathlib
g=pathlib.Path(__file__).resolve().parent.parent/'android'/'app'/'build.gradle';t=g.read_text()
L="    implementation 'com.google.android.play:review:2.0.2'\n"
if 'play:review' not in t:
    i=t.index('dependencies {')+len('dependencies {\n');t=t[:i]+L+t[i:];g.write_text(t)
print('review dep ok')
