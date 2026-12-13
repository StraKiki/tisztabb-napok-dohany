"""Build the I18N table from i18n/*.tsv and inject it into www/index.html.
t*.tsv: hu<TAB>en<TAB>nl.  lang_xx.tsv: hu<TAB>xx (falls back to English when missing)."""
import json,glob,re
EXTRA=['de','es','fr','pl']
d={}
for f in sorted(glob.glob('i18n/t*.tsv')):
    for line in open(f,encoding='utf-8'):
        line=line.rstrip('\n')
        if not line.strip(): continue
        k,en,nl=line.split('\t');d[k.strip()]=[en,nl]
miss={}
for lg in EXTRA:
    m={}
    try:
        for line in open('i18n/lang_%s.tsv'%lg,encoding='utf-8'):
            line=line.rstrip('\n')
            if not line.strip(): continue
            k,v=line.split('\t');m[k.strip()]=v
    except FileNotFoundError: pass
    miss[lg]=sum(1 for k in d if k not in m)
    for k in d: d[k].append(m.get(k,d[k][0]))
p='www/index.html';h=open(p,encoding='utf-8').read()
new='const I18N='+json.dumps(d,ensure_ascii=False,separators=(',',':'))+';'
h,n=re.subn(r'^const I18N=.*;$',lambda m:new,h,count=1,flags=re.M);assert n==1
open(p,'w',encoding='utf-8').write(h);print(len(d),'entries; missing per language:',miss)
