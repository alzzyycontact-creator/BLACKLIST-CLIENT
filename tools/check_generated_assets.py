#!/usr/bin/env python3
"""Regenerate brand files in isolation; compare PNG pixels, not zlib-dependent bytes."""
import importlib.util
from pathlib import Path
import shutil
import tempfile
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]


def check():
    spec = importlib.util.spec_from_file_location('brand_generator', ROOT / 'tools/prepare_brand_assets.py')
    generator = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(generator)
    failures = []
    with tempfile.TemporaryDirectory() as directory:
        temp = Path(directory)
        assets = Path('src/main/resources/assets/blacklist-client')
        inputs = [
            Path('1796129042308.jpg'), Path('lv_0_20261127153738.jpg'),
            assets / 'font/semibold.ttf', assets / 'textures/gui/hud_sdf.png',
            assets / 'textures/gui/hud_sdf.json',
        ]
        for relative in inputs:
            destination = temp / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, destination)
        generator.ROOT = temp
        generator.ASSETS = temp / assets
        generator.GUI = generator.ASSETS / 'textures/gui'
        generator.JAVA = temp / 'src/main/java/com/blacklistclient'
        generator.JAVA.mkdir(parents=True)
        (generator.ASSETS / 'crosshair').mkdir()
        generator.main()
        for expected in sorted((temp / 'src/main').rglob('*')):
            if not expected.is_file():
                continue
            relative = expected.relative_to(temp)
            actual = ROOT / relative
            if not actual.is_file():
                failures.append(str(relative))
            elif expected.suffix == '.png':
                with Image.open(actual) as a, Image.open(expected) as b:
                    if a.size != b.size or a.convert('RGBA').tobytes() != b.convert('RGBA').tobytes():
                        failures.append(str(relative))
            elif actual.read_bytes() != expected.read_bytes():
                failures.append(str(relative))
    for file in failures:
        print(f'::error file={file}::Generated brand content differs from the committed file')
    if not failures:
        print('PASS: regenerated Java content and decoded PNG pixels match; PNG compressor differences are ignored.')
    return 1 if failures else 0


if __name__ == '__main__':
    raise SystemExit(check())
