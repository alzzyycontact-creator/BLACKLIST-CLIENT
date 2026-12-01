#!/usr/bin/env python3
"""Make CI test failures readable through GitHub checks, without changing gates."""
import json
import os
from pathlib import Path
import subprocess


def main():
    log = Path('target/regression-tests.log')
    if not log.is_file():
        return
    text = log.read_text()
    payload = {
        'name': 'Regression test failure details',
        'head_sha': os.environ['GITHUB_SHA'],
        'status': 'completed',
        'conclusion': 'failure',
        'output': {
            'title': 'Regression tests failed (Maven compile is a separate check)',
            'summary': 'Read output.text for the unittest log. Tests remain required and were not bypassed.',
            'text': json.dumps(text[-35000:]),
        },
    }
    destination = Path('target/test-check.json')
    destination.write_text(json.dumps(payload))
    subprocess.run(['gh', 'api', '--method', 'POST',
                    f'repos/{os.environ["GITHUB_REPOSITORY"]}/check-runs',
                    '--input', str(destination), '--jq', '.id'], check=True)


if __name__ == '__main__':
    main()
