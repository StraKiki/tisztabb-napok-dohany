"""Build the I18N table from i18n/*.tsv and inject it into www/index.html."""
import json,glob,re
d={}
for f in sorted(glob.glob('i18n/t*.tsv')):
    for line in open(f,encoding='utf-8'):
        line=line.rstrip('\n')
        if not line.strip(): continue
        k,en,nl=line.split('\t');d[k.strip()]=[en,nl]
p='www/index.html';h=open(p,encoding='utf-8').read()
new='const I18N='+json.dumps(d,ensure_ascii=False,separators=(',',':'))+';'
h,n=re.subn(r'^const I18N=.*;$',lambda m:new,h,count=1,flags=re.M);assert n==1
open(p,'w',encoding='utf-8').write(h);print(len(d),'entries')
