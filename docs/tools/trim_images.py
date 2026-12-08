# -*- coding: utf-8 -*-
"""裁掉图表 PNG 四周空白，并统一最长边不超过 2400 像素。"""
import os

from PIL import Image, ImageChops

DIR = r"D:\term_end\Prj01.2\hometown-trade\docs\diagrams"

for name in sorted(os.listdir(DIR)):
    if not name.endswith(".png"):
        continue
    path = os.path.join(DIR, name)
    im = Image.open(path).convert("RGB")
    bg = Image.new("RGB", im.size, (255, 255, 255))
    diff = ImageChops.difference(im, bg)
    bbox = diff.getbbox()
    if bbox:
        pad = 24
        box = (max(bbox[0] - pad, 0), max(bbox[1] - pad, 0),
               min(bbox[2] + pad, im.width), min(bbox[3] + pad, im.height))
        im = im.crop(box)
    longest = max(im.size)
    if longest > 3600:
        ratio = 3600 / longest
        im = im.resize((int(im.width * ratio), int(im.height * ratio)), Image.LANCZOS)
    im.save(path, optimize=True)
    print(name, im.size)
