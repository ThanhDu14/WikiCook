import runpy
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

HERE = Path(__file__).resolve().parent
rc = runpy.run_path(str(HERE / 'rc-check.py'))
obs = runpy.run_path(str(HERE / 'planner-observations.py'))


class ReleaseTest(unittest.TestCase):
    def test_tag(self):
        sha = '1' * 40
        args = SimpleNamespace(tag='test', sha=sha)
        for remote in [sha + ' refs/tags/test', '2' * 40 + ' refs/tags/test\n' + sha + ' refs/tags/test^{}']:
            with patch.dict(rc['revision'].__globals__, run=unittest.mock.Mock(side_effect=[sha, '', remote, sha])):
                self.assertEqual(rc['revision'](args), sha)
        for remote in ['', '3' * 40 + ' refs/tags/test']:
            with patch.dict(rc['revision'].__globals__, run=unittest.mock.Mock(side_effect=[sha, '', remote])):
                with self.assertRaises(ValueError):
                    rc['revision'](args)

    def test_isolation(self):
        config = rc['configuration']('wcqa', {'app':'app','web':'web'}, Path('/pa4'), 14444, 14445)
        self.assertTrue(config['networks']['default']['internal'])
        services = config['services']
        self.assertNotIn('ports', services['db'])
        self.assertNotIn('ports', services['app'])
        self.assertNotIn('networks', services['app'])
        self.assertTrue(services['migrate']['volumes'][0]['read_only'])
        self.assertEqual(services['app']['environment']['WIKICOOK_AI_MODE'], 'mock')
        self.assertEqual(services['app']['environment']['WIKICOOK_AI_API_KEY'], '')
        for s in services.values():
            for port in s.get('ports', []):
                self.assertTrue(port.startswith('127.0.0.1:'))

    def test_live_evidence(self):
        data = {case: dict.fromkeys(fields, True) for case, fields in obs['CHECKS'].items()}
        evaluate = obs['evaluate']
        self.assertEqual(evaluate(data), {'02':'Blocked','14':'Blocked'})
        data['authorizedLiveRun'] = True
        self.assertEqual(set(evaluate(data).values()), {'Ready for review'})
        del data['02']['aiMode']
        data['14']['noKeyInAssets'] = False
        self.assertEqual(evaluate(data), {'02':'Blocked','14':'Fail'})
        data['02'] = None
        self.assertEqual(evaluate(data)['02'], 'Blocked')


if __name__ == '__main__':
    unittest.main()
