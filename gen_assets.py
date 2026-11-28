"""
Генерирует модель шахеда (Java), текстуры сущности, предметов и очков.
Запуск из корня проекта:  python3 tools/gen_assets.py
Правишь список BOXES / цвета -> запускаешь снова -> модель и текстура остаются согласованными.
"""
import os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/drone_warfare")
CLIENT_JAVA = os.path.join(ROOT, "src/client/java/com/silvxer/dronewarfare/client")
TEX_W, TEX_H = 128, 128
random.seed(136)

# ---------- палитра ----------
BODY   = (206, 209, 213)
BODY_D = (160, 164, 170)
NOSE   = (120, 125, 132)
NOSE_T = (85, 90, 96)
WING   = (196, 200, 205)
WING_T = (150, 155, 162)
FIN    = (178, 183, 189)
ENGINE = (66, 68, 74)
BLADE  = (38, 38, 42)
MARK   = (150, 30, 30)
OUTLINE_K = 0.78

# (имя, группа, x, y, z, dx, dy, dz, цвет)
BOXES = []
def box(name, group, x, y, z, dx, dy, dz, color):
    BOXES.append(dict(name=name, group=group, x=x, y=y, z=z, dx=dx, dy=dy, dz=dz, color=color))

# Нос смотрит в -Z (как у ванильных мобов). Ось Y модели направлена вниз.
box("fuselage", "drone", -2, -2, -14, 4, 4, 26, BODY)
box("nose1",    "drone", -1.5, -1.5, -17, 3, 3, 3, NOSE)   # дробные размеры не используем в UV, см. ниже
box("nose2",    "drone", -1, -1, -19, 2, 2, 2, NOSE_T)
box("engine",   "drone", -2, -2, 12, 4, 4, 3, ENGINE)
# Дельта-крыло ступенями
for i, (z, hs) in enumerate([(-8, 2), (-5, 5), (-2, 8), (1, 11), (4, 14), (7, 16), (10, 18)]):
    box(f"wing{i}", "drone", -hs, 0.5, z, hs * 2, 1, 3, WING)
# Шайбы на концах крыла
box("finL", "drone", -19, -6, 8, 1, 12, 5, FIN)
box("finR", "drone", 18, -6, 8, 1, 12, 5, FIN)
# Пропеллер (отдельная часть, вращается)
box("hub",    "prop", -1, -1, -1, 2, 2, 2, ENGINE)
box("blade1", "prop", -9, -0.5, -0.5, 18, 1, 1, BLADE)
box("blade2", "prop", -0.5, -9, -0.5, 1, 18, 1, BLADE)

# ---------- упаковка в атлас ----------
def uv_size(b):
    dx, dy, dz = int(b["dx"]), int(b["dy"]), int(b["dz"])
    return 2 * (dz + dx), dz + dy
for b in BOXES:
    b["w"], b["h"] = uv_size(b)
x = y = shelf = 0
for b in sorted(BOXES, key=lambda b: -b["h"]):
    if x + b["w"] > TEX_W:
        x, y, shelf = 0, y + shelf + 1, 0
    b["u"], b["v"] = x, y
    x += b["w"] + 1
    shelf = max(shelf, b["h"])
assert y + shelf <= TEX_H, "атлас переполнен"

# ---------- рисуем текстуру сущности ----------
img = Image.new("RGBA", (TEX_W, TEX_H), (0, 0, 0, 0))
px = img.load()
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def fill(x0, y0, w, h, color, border=True, noise=5):
    for yy in range(h):
        for xx in range(w):
            k = 1.0
            if border and (xx in (0, w - 1) or yy in (0, h - 1)) and w > 2 and h > 2:
                k = OUTLINE_K
            n = random.randint(-noise, noise)
            c = shade(color, k)
            px[x0 + xx, y0 + yy] = (max(0, min(255, c[0] + n)), max(0, min(255, c[1] + n)), max(0, min(255, c[2] + n)), 255)

for b in BOXES:
    u, v = b["u"], b["v"]
    dx, dy, dz = int(b["dx"]), int(b["dy"]), int(b["dz"])
    c = b["color"]
    top = shade(c, 1.06); side = shade(c, 0.94); bottom = shade(c, 0.80)
    fill(u + dz, v, dx, dz, top)                         # верх
    fill(u + dz + dx, v, dx, dz, bottom)                 # низ
    fill(u, v + dz, dz, dy, side)                        # право
    fill(u + dz, v + dz, dx, dy, side)                   # перед
    fill(u + dz + dx, v + dz, dz, dy, side)              # лево
    fill(u + 2 * dz + dx, v + dz, dx, dy, side)          # зад

# детали: красная полоса на фюзеляже, тёмные кромки крыла
f = next(b for b in BOXES if b["name"] == "fuselage")
fu, fv, fdx, fdy, fdz = f["u"], f["v"], int(f["dx"]), int(f["dy"]), int(f["dz"])
for yy in range(fdy):
    for xx in (9, 10, 11):
        px[fu + xx, fv + fdz + yy] = (*MARK, 255)                       # правый борт
        px[fu + fdz + fdx + xx, fv + fdz + yy] = (*MARK, 255)           # левый борт
for xx in range(fdx):
    for yy in (8, 9):
        px[fu + fdz + xx, fv + yy] = (*MARK, 255)                       # верх
for b in BOXES:
    if b["name"].startswith("wing"):
        u, v, dx, dz = b["u"], b["v"], int(b["dx"]), int(b["dz"])
        for xx in range(dx):
            px[u + dz + xx, v] = (*shade(WING_T, 0.9), 255)             # передняя кромка (верх)
img.save(os.path.join(ASSETS, "textures/entity/shahed.png"))

# ---------- Java-модель ----------
def fnum(v): return f"{float(v)}f"
lines = []
for group in ("drone", "prop"):
    cubes = ""
    for b in [b for b in BOXES if b["group"] == group]:
        cubes += (f"\n                .texOffs({b['u']}, {b['v']}).addBox("
                  f"{fnum(b['x'])}, {fnum(b['y'])}, {fnum(b['z'])}, {fnum(b['dx'])}, {fnum(b['dy'])}, {fnum(b['dz'])})")
    lines.append((group, cubes))

java = f'''package com.silvxer.dronewarfare.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** СГЕНЕРИРОВАНО tools/gen_assets.py — правь скрипт, а не этот файл. */
public class ShahedModel extends EntityModel<ShahedRenderState> {{
    private final ModelPart drone;
    private final ModelPart prop;

    public ShahedModel(ModelPart root) {{
        super(root);
        this.drone = root.getChild("drone");
        this.prop = this.drone.getChild("prop");
    }}

    public static LayerDefinition createLayer() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition drone = root.addOrReplaceChild("drone",
                CubeListBuilder.create(){lines[0][1]},
                PartPose.offset(0.0f, 20.0f, 0.0f));

        drone.addOrReplaceChild("prop",
                CubeListBuilder.create(){lines[1][1]},
                PartPose.offset(0.0f, 0.0f, 16.0f));

        return LayerDefinition.create(mesh, {TEX_W}, {TEX_H});
    }}

    @Override
    public void setupAnim(ShahedRenderState state) {{
        super.setupAnim(state);
        // нос смотрит в -Z, положительный xRot = нос вниз
        this.drone.xRot = state.xRot * Mth.DEG_TO_RAD;
        // крен убран, пропеллер крутится
        this.prop.zRot = state.ageInTicks * 2.4f;
    }}
}}
'''
open(os.path.join(CLIENT_JAVA, "ShahedModel.java"), "w").write(java)

# ---------- иконки предметов 16x16 ----------
def new16(): return Image.new("RGBA", (16, 16), (0, 0, 0, 0))
OUT = (50, 52, 58, 255)

# шахед
im = new16(); d = ImageDraw.Draw(im)
d.polygon([(8, 2), (1, 13), (15, 13)], fill=(198, 202, 207, 255), outline=OUT)
d.rectangle([7, 1, 8, 14], fill=(222, 225, 229, 255), outline=OUT)
d.rectangle([1, 9, 1, 13], fill=(120, 124, 130, 255)); d.rectangle([14, 9, 14, 13], fill=(120, 124, 130, 255))
d.rectangle([5, 14, 10, 14], fill=(35, 35, 40, 255))
d.rectangle([7, 4, 8, 5], fill=(150, 30, 30, 255))
im.save(os.path.join(ASSETS, "textures/item/shahed.png"))

# пульт
im = new16(); d = ImageDraw.Draw(im)
d.line([(12, 0), (12, 4)], fill=(30, 30, 34, 255))
d.rounded_rectangle([2, 4, 13, 15], radius=2, fill=(58, 62, 70, 255), outline=(25, 26, 30, 255))
d.rectangle([4, 6, 11, 8], fill=(40, 150, 90, 255))                     # экран
for cx in (5, 10):
    d.ellipse([cx - 1, 10, cx + 1, 12], fill=(150, 155, 165, 255), outline=(25, 26, 30, 255))   # стики
d.rectangle([7, 13, 8, 14], fill=(200, 40, 40, 255))                    # красная кнопка
im.save(os.path.join(ASSETS, "textures/item/remote_control.png"))

# очки
im = new16(); d = ImageDraw.Draw(im)
d.rectangle([0, 6, 15, 8], fill=(38, 38, 44, 255))                      # ремешок
d.rounded_rectangle([1, 4, 14, 11], radius=2, fill=(30, 30, 36, 255), outline=(12, 12, 16, 255))
d.rectangle([3, 6, 6, 9], fill=(70, 220, 235, 255)); d.rectangle([9, 6, 12, 9], fill=(70, 220, 235, 255))
d.point([(3, 6), (9, 6)], fill=(200, 255, 255, 255))
d.rectangle([7, 1, 8, 3], fill=(60, 60, 66, 255))                       # антенна
d.point([(7, 0)], fill=(220, 40, 40, 255))
im.save(os.path.join(ASSETS, "textures/item/fpv_goggles.png"))

# ---------- текстура очков на голове (humanoid layer, 64x32) ----------
g = Image.new("RGBA", (64, 32), (0, 0, 0, 0)); gp = g.load()
STRAP = (34, 34, 40, 255); HOUSING = (22, 22, 27, 255); LENS = (70, 220, 235, 255); LENS_H = (210, 255, 255, 255)
# боковые грани головы: право (0,8), перед (8,8), лево (16,8), зад (24,8) — по 8x8
for fx in (0, 8, 16, 24):
    for yy in (11, 12, 13):
        for xx in range(8):
            gp[fx + xx, yy] = STRAP
# корпус очков спереди
for yy in range(10, 14):
    for xx in range(8, 16):
        gp[xx, yy] = HOUSING
for lx in (9, 12):                      # линзы 2x2 + блик
    for yy in (11, 12):
        for xx in (lx, lx + 1):
            gp[xx, yy] = LENS
    gp[lx, 11] = LENS_H
# верх: антенна-светодиод
for xx in (11, 12):
    gp[xx, 2] = (220, 40, 40, 255)
g.save(os.path.join(ASSETS, "textures/entity/equipment/humanoid/fpv_goggles.png"))

print("OK. Атлас:", TEX_W, "x", TEX_H, " боксов:", len(BOXES))
