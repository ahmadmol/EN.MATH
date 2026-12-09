from pathlib import Path
import urllib.request, re, hashlib, json
root=Path(__file__).resolve().parents[1]
fonts=root/'app/src/main/res/font';fonts.mkdir(exist_ok=True)
licenses=root/'docs/licenses';licenses.mkdir(parents=True,exist_ok=True)
records=[]
def download(url,path):
    if not path.exists():
        with urllib.request.urlopen(url,timeout=45) as response:data=response.read()
        path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    records.append({'path':str(path.relative_to(root)),'url':url,'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
# KaTeX was removed in E01 (math renders natively in Compose); see ENMATH_PROGRAM/evidence/E01/DELETED.md.
google='https://raw.githubusercontent.com/google/fonts/main/ofl/'
download(google+'ibmplexsansarabic/IBMPlexSansArabic-Regular.ttf',fonts/'ibm_plex_arabic.ttf')
download(google+'ibmplexsansarabic/OFL.txt',licenses/'IBM-Plex-OFL.txt')
download(google+'inter/Inter%5Bopsz,wght%5D.ttf',fonts/'inter.ttf')
download(google+'inter/OFL.txt',licenses/'Inter-OFL.txt')
(root/'docs/vendor-assets.json').write_text(json.dumps(records,indent=2))
print('Vendored',len(records),'offline assets')
