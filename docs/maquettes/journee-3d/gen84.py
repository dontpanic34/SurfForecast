# Encart marée (sa disposition) : Marée, Haute, 2 heures, jauge, 2 heures, Basse, tout centré.
# Usage (après gen83) : python3 -I gen84.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, """'<div class="lh"><span class="mo">'+(u?'Haute':'Basse')+'</span>'+V.filter(""", """(u?'<span class="mo">Haute</span>':'')+'<div class="lh">'+V.filter(""")
    h = remplace(h, """'</em>';}).join('')+'</div>';""", """'</em>';}).join('')+'</div>'+(u?'':'<span class="mo">Basse</span>');""")
    h = remplace(h, "width:240px;height:112px}", "width:240px;height:122px;margin-bottom:-10px}")
    h = remplace(h, "display:grid;grid-template-columns:62px 82px 92px;width:240px;height:37px;align-items:center;justify-items:center;line-height:37px", "display:grid;grid-template-columns:1fr 1fr;width:204px;height:29px;align-items:center;justify-items:center;line-height:29px")
    h = remplace(h, ".mo{font-size:19px;font-weight:700;justify-self:start;opacity:.95}", ".mo{font-size:18px;font-weight:700;line-height:17px;height:17px;opacity:.95}")
    h = remplace(h, "gap:4px;height:32px}", "gap:4px;height:28px}")
    h = remplace(h, ".tu{width:160px;height:32px}", ".tu{width:160px;height:28px}")
    h = remplace(h, 'class="tu" viewBox="0 0 160 32"', 'class="tu" viewBox="0 2 160 28"')
    h = remplace(h, '<clipPath id="tuc"><rect width="160" height="32" rx="16"/>', '<clipPath id="tuc"><rect y="2" width="160" height="28" rx="14"/>')
    h = remplace(h, '<rect x="1" y="1" width="158" height="30" rx="15" fill="none"', '<rect x="1" y="3" width="158" height="26" rx="13" fill="none"')
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
