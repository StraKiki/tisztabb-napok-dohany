"""Automatikus Android-mentés: az app adatai (a WebView tárhelye is) mentődnek a felhasználó Google-fiókjába és eszközcserekor átkerülnek."""
import re,pathlib
m=pathlib.Path('android/app/src/main/AndroidManifest.xml');s=m.read_text()
x=pathlib.Path('android/app/src/main/res/xml');x.mkdir(parents=True,exist_ok=True)
(x/'backup_rules.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<full-backup-content>\n  <include domain="root" path="."/>\n  <include domain="file" path="."/>\n  <include domain="database" path="."/>\n  <include domain="sharedpref" path="."/>\n</full-backup-content>\n')
(x/'data_extraction_rules.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<data-extraction-rules>\n  <cloud-backup>\n    <include domain="root" path="."/>\n    <include domain="file" path="."/>\n    <include domain="database" path="."/>\n    <include domain="sharedpref" path="."/>\n  </cloud-backup>\n  <device-transfer>\n    <include domain="root" path="."/>\n    <include domain="file" path="."/>\n    <include domain="database" path="."/>\n    <include domain="sharedpref" path="."/>\n  </device-transfer>\n</data-extraction-rules>\n')
s=re.sub(r'\s+android:(allowBackup|fullBackupContent|dataExtractionRules)="[^"]*"','',s)
s,n=re.subn(r'<application\b','<application android:allowBackup="true" android:fullBackupContent="@xml/backup_rules" android:dataExtractionRules="@xml/data_extraction_rules"',s,count=1);assert n==1
m.write_text(s);print('backup rules ok')
