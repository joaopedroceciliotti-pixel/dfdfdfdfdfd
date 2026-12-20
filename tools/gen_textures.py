import random, math
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

random.seed(1313); np.random.seed(1313)

def noisy(color, amt=10):
    return tuple(max(0, min(255, c + random.randint(-amt, amt))) for c in color) + (255,)

def fill(img, box, color, amt=8):
    x0, y0, x1, y1 = box
    px = img.load()
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = noisy(color, amt)

def humanoid(name, skin, suit, hands, face_fn, eye_pixels):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    fill(img, (0, 0, 32, 16), skin)          # cabeca
    fill(img, (16, 16, 40, 32), suit, 5)     # tronco
    fill(img, (40, 16, 56, 32), suit, 5)     # braco dir
    fill(img, (32, 48, 48, 64), suit, 5)     # braco esq
    fill(img, (0, 16, 16, 32), suit, 4)      # perna dir
    fill(img, (16, 48, 32, 64), suit, 4)     # perna esq
    # maos/pulsos palidos (parte de baixo dos bracos)
    for (x0, x1, y0) in ((40, 56, 28), (32, 48, 60)):
        fill(img, (x0, y0, x1, y0 + 4), hands, 6)
    face_fn(img)
    eyes = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    ep = eyes.load()
    for (x, y, c) in eye_pixels:
        ep[x, y] = c
    img.save(f"entity/{name}.png"); eyes.save(f"entity/{name}_eyes.png")

def stalker_face(img):
    d = ImageDraw.Draw(img)
    # orbitas vazias
    for x0 in (9, 13):
        d.rectangle((x0, 10, x0 + 1, 13), fill=(4, 4, 6, 255))
    # sorriso largo demais, com dentes finos
    d.line((9, 14, 14, 14), fill=(6, 6, 8, 255))
    d.point((8, 13), fill=(6, 6, 8, 255)); d.point((15, 13), fill=(6, 6, 8, 255))
    for x in (9, 11, 13):
        d.point((x, 15), fill=(225, 225, 225, 255))
    # veias escuras na testa
    for x, y in ((10, 8), (11, 9), (12, 9), (13, 8)):
        d.point((x, y), fill=(120, 120, 128, 255))

humanoid("stalker", (205, 205, 210), (16, 16, 19), (190, 190, 196), stalker_face,
         [(9, 12, (255, 255, 255, 255)), (10, 12, (255, 255, 255, 255)),
          (13, 12, (255, 255, 255, 255)), (14, 12, (255, 255, 255, 255))])

def watcher_face(img):
    d = ImageDraw.Draw(img)
    for x0 in (9, 13):
        d.rectangle((x0, 11, x0 + 1, 12), fill=(0, 0, 0, 255))

humanoid("watcher", (9, 9, 11), (7, 7, 9), (9, 9, 11), watcher_face,
         [(9, 11, (255, 40, 40, 255)), (10, 11, (255, 255, 255, 255)),
          (9, 12, (255, 40, 40, 255)), (10, 12, (255, 40, 40, 255)),
          (13, 11, (255, 255, 255, 255)), (14, 11, (255, 40, 40, 255)),
          (13, 12, (255, 40, 40, 255)), (14, 12, (255, 40, 40, 255))])

# ---- vinheta 256x256 (alpha cresce nas bordas, tom sangue seco) ----
n = 256
yy, xx = np.mgrid[0:n, 0:n]
r = np.sqrt(((xx - n / 2) / (n / 2)) ** 2 + ((yy - n / 2) / (n / 2)) ** 2)
a = np.clip((r - 0.30) / 0.80, 0, 1) ** 1.7
a = np.clip(a * 1.15, 0, 1)
vig = np.zeros((n, n, 4), dtype=np.uint8)
vig[..., 0] = (28 * (1 - a * 0.3)).astype(np.uint8)
vig[..., 1] = 0
vig[..., 2] = 2
vig[..., 3] = (a * 255).astype(np.uint8)
Image.fromarray(vig, "RGBA").save("gui/vignette.png")

# ---- icone do olho 16x16 ----
eye = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(eye)
d.ellipse((0, 4, 15, 11), fill=(232, 232, 232, 255), outline=(10, 0, 0, 255))
d.ellipse((5, 4, 10, 11), fill=(170, 20, 20, 255))
d.rectangle((7, 5, 8, 10), fill=(0, 0, 0, 255))
d.point((6, 6), fill=(255, 255, 255, 255))
eye.save("gui/eye.png")

# ---- tela do susto 256x256 ----
S = 256
face = Image.new("RGBA", (S, S), (0, 0, 0, 255))
d = ImageDraw.Draw(face)
d.ellipse((50, 8, 206, 252), fill=(196, 196, 202, 255))
# rachaduras
for _ in range(26):
    x, y = random.randint(60, 196), random.randint(20, 240)
    d.line((x, y, x + random.randint(-14, 14), y + random.randint(8, 26)), fill=(110, 110, 118, 255), width=1)
# orbitas enormes
d.ellipse((68, 84, 124, 150), fill=(0, 0, 0, 255))
d.ellipse((132, 84, 188, 150), fill=(0, 0, 0, 255))
d.ellipse((92, 112, 100, 122), fill=(255, 255, 255, 255))
d.ellipse((156, 112, 164, 122), fill=(255, 255, 255, 255))
# boca escancarada com dentes
d.polygon([(72, 176), (184, 176), (176, 214), (150, 246), (106, 246), (80, 214)], fill=(0, 0, 0, 255))
for i in range(9):
    x = 78 + i * 12
    d.polygon([(x, 176), (x + 12, 176), (x + 6, 176 + 22 + (i % 2) * 8)], fill=(238, 238, 232, 255))
for i in range(7):
    x = 90 + i * 13
    d.polygon([(x, 246), (x + 13, 246), (x + 6, 246 - 20 - (i % 2) * 8)], fill=(238, 238, 232, 255))
# arranhoes vermelhos
for _ in range(14):
    x, y = random.randint(0, S), random.randint(0, S)
    d.line((x, y, x + random.randint(-50, 50), y + random.randint(20, 90)), fill=(120, 0, 0, 255), width=1)
arr = np.array(face).astype(np.int16)
arr[..., :3] += np.random.randint(-18, 18, (S, S, 1))
yy, xx = np.mgrid[0:S, 0:S]
rr = np.sqrt(((xx - S / 2) / (S / 2)) ** 2 + ((yy - S / 2) / (S / 2)) ** 2)
arr[..., :3] = (arr[..., :3] * np.clip(1.25 - rr * 0.9, 0.15, 1)[..., None])
Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").filter(ImageFilter.GaussianBlur(0.6)).save("gui/jumpscare.png")

# ---- item: tonico 16x16 ----
t = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(t)
d.rectangle((6, 1, 9, 3), fill=(150, 110, 70, 255))          # rolha
d.rectangle((6, 4, 9, 5), fill=(200, 220, 225, 200))         # gargalo
d.ellipse((2, 5, 13, 15), fill=(190, 215, 225, 230), outline=(60, 80, 90, 255))
d.ellipse((3, 8, 12, 14), fill=(120, 255, 190, 255))         # liquido brilhante
d.ellipse((4, 9, 7, 11), fill=(210, 255, 235, 255))
t.save("item/sanity_tonic.png")

# ---- item + bloco: vela ritual ----
def wax():
    c = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = c.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = noisy((226, 218, 196), 7)
    d = ImageDraw.Draw(c)
    for x in (2, 6, 10, 13):                                   # cera vermelha escorrendo
        L = random.randint(4, 12)
        d.line((x, 0, x, L), fill=(140, 18, 22, 255))
        d.point((x, L + 1), fill=(120, 14, 18, 255))
    return c
wax().save("block/ritual_candle.png")
flame = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(flame)
d.polygon([(8, 0), (12, 7), (11, 13), (8, 15), (5, 13), (4, 7)], fill=(255, 150, 20, 255))
d.polygon([(8, 5), (10, 9), (9, 13), (8, 14), (7, 13), (6, 9)], fill=(255, 235, 120, 255))
flame.save("block/ritual_candle_flame.png")
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(it)
d.rectangle((4, 14, 11, 15), fill=(70, 60, 55, 255))
d.rectangle((6, 5, 9, 13), fill=(226, 218, 196, 255), outline=(120, 110, 95, 255))
d.line((7, 6, 7, 10), fill=(140, 18, 22, 255)); d.line((9, 6, 9, 8), fill=(140, 18, 22, 255))
d.line((8, 3, 8, 4), fill=(30, 30, 30, 255))
d.polygon([(8, 0), (10, 2), (8, 4), (6, 2)], fill=(255, 170, 40, 255))
it.save("item/ritual_candle.png")
print("texturas ok")
