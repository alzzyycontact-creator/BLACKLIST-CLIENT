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


if __name__ == '__main__':
    main()
