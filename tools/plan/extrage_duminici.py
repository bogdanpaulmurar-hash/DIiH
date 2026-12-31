import json,re,sys,datetime as dt
months='Ianuarie Februarie Martie Aprilie Mai Iunie Iulie August Septembrie Octombrie Noiembrie Decembrie'.split()
res={}; m=d=None
for line in open(sys.argv[1],encoding='utf-8'):
    h=re.match(r'### ('+'|'.join(months)+r') 2028',line)
    if h: m=months.index(h[1])+1; continue
    x=re.match(r'- \*\*(\d+)\*\* ',line)
    if x: d=int(x[1]); continue
    if m and d and line.startswith('Ap.') and 'Ev.' in line:
        ap,ev=line.strip().split('·')[0].split('Ev.',1)
        clean=lambda s:re.sub(r'\s*\([^)]*\)','',s).strip(' ;')
        if dt.date(2028,m,d).weekday()==6: res.setdefault(f'{m:02d}-{d:02d}',[clean(ap),'Ev. '+clean(ev)])
json.dump(res,open(sys.argv[2],'w',encoding='utf-8'),ensure_ascii=False,separators=(',',':'))
print(len(res))
miss=[str(x) for x in (dt.date(2028,1,2)+dt.timedelta(7*i) for i in range(53)) if x.strftime('%m-%d') not in res]
print('duminici fără Ev:',miss)
