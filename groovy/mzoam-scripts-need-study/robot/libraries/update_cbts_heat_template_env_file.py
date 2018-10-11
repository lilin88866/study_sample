#pylint: disable=too-many-locals
#pylint: disable=too-many-statements

import logging
import os

def update_cbts_heat_template_env_file(heat_template_env_source_file_name,
                                       heat_template_env_destination_file_name,
                                       image_name,
                                       heat_template_env_parameters):
    """ Function for updating cbts heat template env file. """
    logging.info('Opening %s file and writing to %s file and using env parameters %s',
                 heat_template_env_source_file_name, heat_template_env_destination_file_name, heat_template_env_parameters)
    try:
        os.remove(heat_template_env_destination_file_name)
    except OSError:
        pass

    oam_image_id = "%s_OAM" % image_name
    ccp_image_id = "%s_cCP" % image_name
    ces_image_id = "%s_Cell" % image_name
    ues_image_id = "%s_UE" % image_name
    uvm_image_id = "%s_OAM" % image_name

    with open(heat_template_env_source_file_name, "rt") as fin:
        with open(heat_template_env_destination_file_name, "wt") as fout:
            for line in fin:
                line = line.replace('34fd44e3-634a-42cc-8390-2d77e23bd788',heat_template_env_parameters['oamNetworkId'])
                line = line.replace('10.107.58.177',heat_template_env_parameters['oamNetworkIpAddresses'])
                line = line.replace('10.107.58.178',heat_template_env_parameters['traceNetworkIpAddress'])
                line = line.replace('a20d4a5f-e100-4414-be4e-625a52e883c4',heat_template_env_parameters['fronthaulExternalNetworkId'])
                line = line.replace('5a65de38-ccab-48cf-b8cb-d1edd4280c6a',heat_template_env_parameters['cplane0ExternalNetworkId'])
                line = line.replace('f5adecd3-3f6e-4e26-a8d3-744d2105044d',heat_template_env_parameters['cplane1ExternalNetworkId'])
                line = line.replace('c0561709-8d5c-4ab0-a870-aada51422ba8',heat_template_env_parameters['uplane0ExternalNetworkId'])
                line = line.replace('Asia/Shanghai',heat_template_env_parameters['timeZone'])
                line = line.replace('10.56.126.22',heat_template_env_parameters['ntpServersIpAddress'])
                line = line.replace('10.56.126.31',heat_template_env_parameters['dnsForwardersIpAddress'])
                line = line.replace('vBTS-RCP20',heat_template_env_parameters['vnfName'])
                line = line.replace('cluster_id: 8','cluster_id: '+heat_template_env_parameters['clusterId'])
                line = line.replace('Internal',heat_template_env_parameters['internalProviderNetworks'])
                line = line.replace('BTS-OAM',heat_template_env_parameters['oamFlavorId'])
                line = line.replace('oam: CIU_RCP2.0_17.33.1_watchdog-disabled','oam: '+oam_image_id)
                line = line.replace('BTS-CCP',heat_template_env_parameters['ccpFlavorId'])
                line = line.replace('ccp: CIU_RCP2.0_17.33.1_watchdog-disabled','ccp: '+ccp_image_id)
                line = line.replace('BTS-CES',heat_template_env_parameters['cesFlavorId'])
                line = line.replace('ces: CIU_RCP2.0_17.33.1_watchdog-disabled','ces: '+ces_image_id)
                line = line.replace('BTS-UES',heat_template_env_parameters['uesFlavorId'])
                line = line.replace('ues: CIU_RCP2.0_17.33.1_watchdog-disabled','ues: '+ues_image_id)
                line = line.replace('BTS-UVM',heat_template_env_parameters['uvmFlavorId'])
                line = line.replace('uvm_image: rcp2.0-ci_r18104-170730-175847','uvm_image: '+uvm_image_id)
                line = line.replace('cpu_type: v4','cpu_type: '+heat_template_env_parameters['cpuType'])
                fout.write(line)