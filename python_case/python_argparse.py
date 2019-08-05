__author__ = 'welwu'

from argparse import ArgumentParser




def get_parser():
    _parser = ArgumentParser()
    _parser.add_argument('--test_set_id', '-setid', default='', type=str, help='the QC test set id')
    required_arguments = _parser.add_argument_group('required arguments')
    required_arguments.add_argument('--baseline', '-b', type=str, help='software baseline under test', required=True)
    required_arguments.add_argument('--lastbuild', '-l', type=str, help='last build for rollback', required=True)
    required_arguments.add_argument('--testset', '-t', type=str, help='test case folder', required=True)
    required_arguments.add_argument('--config', '-g', type=str, help='test line config folder or file', required=True)
    required_arguments.add_argument('--reporter', '-rep', type=str, help='need report result')

    return _parser

parser = get_parser()

if __name__ == '__main__':
    # python -u run_tests.py --baseline CBTS00_FSM4_9999_000723_000000 --testset "[{u'test_instance_id': u'63017'}]" --config 3149_CBTS/env_config_1.yaml --reporter {coop:false,wft:false,qc:false}
    parser = get_parser()
    args = parser.parse_args()
    print args 