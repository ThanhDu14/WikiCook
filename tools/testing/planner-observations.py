"""Check redacted observations from an authorized run. No browser, credentials or network."""
import json
import sys
from pathlib import Path

CHECKS = {
    '02': ['aiMode', 'acceptedAtLeastOne', 'monWedBreakfastSlotsOnly', 'threeServings',
           'maxThirtyMinutes', 'distinctPublishedManifestIds', 'noSnack', 'dietAllergyExclusions',
           'emptySlotsExplained', 'manualLunchIntact', 'profileStillFourAndFortyFive'],
    '14': ['approvedReleaseAssets', 'browserPlannerCallsWikiCookOnly', 'serverOnlyAuthentication',
           'noKeyInAssets', 'noKeyInBrowserTrafficOrErrors', 'minimalGenerationBody',
           'minimalQueryEmbeddingBody', 'noIdentityInGeneration', 'noIdentityInQueryEmbedding',
           'noIdentityInPayloadLogs', 'noIdentityInStoredConstraints'],
}


def evaluate(data):
    if data.get('authorizedLiveRun') is not True:
        return {case: 'Blocked' for case in CHECKS}
    result = {}
    for case, fields in CHECKS.items():
        findings = [(data.get(case) or {}).get(field) for field in fields]
        if any(value is False for value in findings):
            result[case] = 'Fail'
        elif all(value is True for value in findings):
            result[case] = 'Ready for review'
        else:
            result[case] = 'Blocked'
    return result


if __name__ == '__main__':
    if len(sys.argv) != 2:
        raise SystemExit('Supply --template or a redacted JSON file')
    if sys.argv[1] == '--template':
        print(json.dumps({'authorizedLiveRun': False, **{
            case: dict.fromkeys(fields) for case, fields in CHECKS.items()}}, indent=2))
    else:
        result = evaluate(json.loads(Path(sys.argv[1]).read_text()))
        print(json.dumps(result))
        sys.exit(0 if set(result.values()) == {'Ready for review'} else 1)
