"""Range les captures côte à côte, chaque écran à 390 px de large : captures/planche-*.jpg"""
from PIL import Image
for v, n in (('nouveau-a', 5), ('nouveau-b', 5), ('spot', 4), ('ou', 4)):
    c = Image.new('RGB', (n * 400 + 10, 864), (58, 67, 72))
    for k in range(n):
        c.paste(Image.open(f'captures/{v}-{k + 1}.png').convert('RGB').resize((390, 844), Image.LANCZOS), (10 + k * 400, 10))
    c.save(f'captures/planche-{v}.jpg', quality=88)
