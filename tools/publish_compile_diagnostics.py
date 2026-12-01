#!/usr/bin/env python3
"""Publish bounded, readable javac output to a GitHub check (no source changes)."""
import json
import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
DIAGNOSTICS = ROOT / 'target/diagnostics'


def main():
    DIAGNOSTICS.mkdir(parents=True, exist_ok=True)
    log = DIAGNOSTICS / 'client-javac.log'
    if not log.exists():
        log = DIAGNOSTICS / 'maven-package.log'
    text = log.read_text() if log.exists() else 'No full compiler output; dependency preparation may have failed.'
    report = DIAGNOSTICS / 'client-compile.json'
    compiled = report.exists() and json.loads(report.read_text())['client_compilation_verified']
    error_file = DIAGNOSTICS / 'client-errors.json'
    overview = ''
    if error_file.exists():
        errors = json.loads(error_file.read_text())
        focus = [error for error in errors['errors'] if '/account/' in error['file'] or error['file'].endswith('HitFXModule.java')]
        overview = (f"Total javac errors: {errors['count']}\n\nTop files:\n```json\n"
                    + json.dumps(dict(list(errors['by_file'].items())[:30]), indent=2)
                    + '\n```\n\nAccount/HitFX diagnostics:\n```json\n' + json.dumps(focus[:60], indent=2) + '\n```\n\n')
    payload = {
        'name': 'Full client compiler diagnostics', 'head_sha': os.environ['GITHUB_SHA'],
        'status': 'completed', 'conclusion': 'success' if compiled else 'failure',
        'details_url': f'https://github.com/{os.environ["GITHUB_REPOSITORY"]}/actions/runs/{os.environ["GITHUB_RUN_ID"]}',
        'output': {
            'title': 'Client compiled (game launch not tested)' if compiled else 'Client build is still failing; no mod artifact',
            'summary': (overview[:18000] + 'Real Minecraft/Fabric classpath compile. Full log is available in the diagnostics artifact.\n\n```text\n'
                        + text[:38000].replace('```', "'''") + '\n```\n' + text[-3000:].replace('```', "'''")),
        },
    }
    path = DIAGNOSTICS / 'github-check.json'
    path.write_text(json.dumps(payload))
    result = subprocess.run(['gh', 'api', '--method', 'POST', f'repos/{os.environ["GITHUB_REPOSITORY"]}/check-runs',
                             '--input', str(path), '--jq', '.id'], capture_output=True, text=True)
    # A permission failure must not conceal the original compile status.
    if result.returncode:
        print('Could not publish the auxiliary check; read the workflow diagnostic artifact instead.')
        print(result.stderr)
    else:
        print('Published compiler check:', result.stdout.strip())

    # Artifact storage can be unreachable in restricted build-recovery environments.
    # Publish lossless, bounded pages through the GitHub API too, rather than
    # silently dropping the middle of the compiler output. Each page stays below
    # GitHub's 65,535-byte check-output limit, including non-ASCII diagnostics.
    documents = [('Compiler log', text)]
    proposal = DIAGNOSTICS / 'source-recovery.patch'
    if proposal.is_file() and proposal.stat().st_size:
        documents.append(('Source recovery proposal', proposal.read_text()))
    for label, document in documents:
        encoded = document.encode('utf-8')
        pages = []
        while encoded:
            page = encoded[:40000].decode('utf-8', errors='ignore')
            pages.append(page)
            encoded = encoded[len(page.encode('utf-8')):]
        for index, page in enumerate(pages):
            page_payload = dict(payload)
            page_payload['name'] = f'{label} {index + 1:03d}/{len(pages):03d}'
            page_payload['output'] = {
                'title': f'{label}, page {index + 1} of {len(pages)}',
                'summary': 'Lossless diagnostic page; decode output.text as JSON. Proposals are not build inputs.',
                'text': json.dumps(page, ensure_ascii=False),
            }
            path.write_text(json.dumps(page_payload))
            page_result = subprocess.run(
                ['gh', 'api', '--method', 'POST',
                 f'repos/{os.environ["GITHUB_REPOSITORY"]}/check-runs',
                 '--input', str(path), '--jq', '.id'], capture_output=True, text=True)
            if page_result.returncode:
                print(f'Could not publish {label} page {index + 1}: {page_result.stderr}')
                break
            print(f'Published {label} page {index + 1}: {page_result.stdout.strip()}')


if __name__ == '__main__':
    main()
