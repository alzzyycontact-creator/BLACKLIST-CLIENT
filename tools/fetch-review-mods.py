#!/usr/bin/env python3
"""CI-only compatibility inputs. Fetch Fabric/MC-matched public releases and verify hashes.
Nothing downloaded here is added to the distributed BlackList JAR.
"""
import hashlib
import json
from pathlib import Path
import urllib.request
import urllib.parse

root = Path('run/mods')
root.mkdir(parents=True, exist_ok=True)
manifest = []
for slug in ('no-chat-reports', 'viafabricplus'):
    query = urllib.parse.urlencode({'loaders': '["fabric"]', 'game_versions': '["1.21.11"]'})
    request = urllib.request.Request(f'https://api.modrinth.com/v2/project/{slug}/version?{query}',
                                     headers={'User-Agent': 'BlackList-compatibility-CI/0.0.1'})
    with urllib.request.urlopen(request, timeout=60) as response:
        versions = json.load(response)
    if not versions:
        raise RuntimeError(f'No Fabric 1.21.11 release available for {slug}; compatibility is NOT verified')
    release = next((v for v in versions if v['version_type'] == 'release'), versions[0])
    assert 'fabric' in release['loaders'] and '1.21.11' in release['game_versions']
    artifact = next(f for f in release['files'] if f['primary'])
    url = artifact['url']
    if urllib.parse.urlparse(url).hostname != 'cdn.modrinth.com':
        raise RuntimeError('Unexpected artifact host')
    with urllib.request.urlopen(url, timeout=120) as response:
        data = response.read(100_000_001)
    assert len(data) <= 100_000_000
    assert hashlib.sha512(data).hexdigest() == artifact['hashes']['sha512']
    filename = Path(artifact['filename']).name
    assert filename.endswith('.jar')
    (root / filename).write_bytes(data)
    manifest.append({'project': slug, 'version': release['version_number'], 'version_id': release['id'],
                     'filename': filename, 'sha512': artifact['hashes']['sha512']})
Path('package-review-mods.json').write_text(json.dumps(manifest, indent=2))
print(json.dumps(manifest, indent=2))
