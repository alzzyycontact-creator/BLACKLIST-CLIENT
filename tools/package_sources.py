#!/usr/bin/env python3
"""Create an auditable source-only ZIP, never a runnable Minecraft mod."""
import argparse
import hashlib
import json
from pathlib import Path
import zipfile

ROOT = Path(__file__).resolve().parents[1]
DIRECTORIES = ('src', 'tools', 'tests', 'docs', '.github')
FILES = (
    'pom.xml', 'build.gradle', 'settings.gradle', 'README.md', 'BUILD_STATUS.md', 'BUILD_INSTRUCTIONS.md',
    'LICENSE', 'NOTICE.md', '.gitignore', '1796129042308.jpg', 'lv_0_20261127153738.jpg',
)
PREFIX = 'BlackListClient-1.21.11-source'


def selected_files(root):
    """Explicit allowlist also works when the project was extracted without .git."""
    selected = []
    for directory in DIRECTORIES:
        base = root / directory
        if base.exists():
            selected.extend(path for path in base.rglob('*') if path.is_file())
    selected.extend(root / name for name in FILES if (root / name).is_file())
    result = []
    for path in selected:
        relative = path.relative_to(root)
        excluded = {'.git', '.venv', '.arena', '.cache', '__pycache__', 'node_modules', 'target', 'build', 'deliverables'}
        if excluded.intersection(relative.parts) or path.suffix in ('.pyc', '.class'):
            continue
        if path.name == '.env' or path.name.startswith('.env.'):
            continue
        if path.is_symlink() or not path.resolve().is_relative_to(root.resolve()):
            raise ValueError(f'Refusing a symlink or external file: {relative}')
        result.append(path)
    return sorted(set(result), key=lambda p: p.relative_to(root).as_posix())


def create_bundle(root, output):
    root, output = Path(root).resolve(), Path(output).resolve()
    paths = selected_files(root)
    if not (root / 'pom.xml').is_file() or not (root / 'src/main/java').is_dir():
        raise ValueError('A source tree and pom.xml are required')
    output.parent.mkdir(parents=True, exist_ok=True)
    manifest = {
        'kind': 'source-only', 'minecraft': '1.21.11', 'loader': 'fabric',
        'runnable_mod': False, 'client_compilation_verified': False,
        'note': 'See BUILD_INSTRUCTIONS.md and BUILD_STATUS.md before attempting a client build.',
        'files': {},
    }
    def write(archive, relative, content):
        info = zipfile.ZipInfo(f'{PREFIX}/{relative}', date_time=(1980, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.external_attr = 0o100644 << 16
        archive.writestr(info, content)
    with zipfile.ZipFile(output, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=6) as archive:
        for path in paths:
            relative = path.relative_to(root).as_posix()
            content = path.read_bytes()
            write(archive, relative, content)
            manifest['files'][relative] = {'bytes': len(content), 'sha256': hashlib.sha256(content).hexdigest()}
        write(archive, 'BUNDLE_MANIFEST.json', (json.dumps(manifest, indent=2) + '\n').encode())
    return manifest


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, default=ROOT / 'target/BlackListClient-1.21.11-sources.zip')
    args = parser.parse_args()
    manifest = create_bundle(ROOT, args.output)
    print(f'Source ZIP: {args.output} ({len(manifest["files"])} files). This is NOT a runnable mod JAR.')


if __name__ == '__main__':
    main()
