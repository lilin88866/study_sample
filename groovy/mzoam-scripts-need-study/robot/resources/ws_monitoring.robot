*** Settings ***
Library    SSHLibrary
Library    String

*** Variables ***
${MON_DIR}           CBTS_CI

*** Keywords ***
Start sctp dump with ${dump_name} on oam ${address} with ${username} and ${password}
    Open Connection         ${address}     alias=oam.sctpdump
    Login                   ${username}    ${password}
    Execute Command         mkdir -p ${MON_DIR}
    ${hostname}=            Execute Command         hostname
    Write                   tcpdump -U -s0 -i any ip proto 132 -w ${MON_DIR}/${dump_name}_${hostname}_ws_sctp.pcap

Stop sctp dump on oam
    Switch Connection       oam.sctpdump
    Execute Command         killall -9 tcpdump
    Close Connection

Start sctp dump with ${dump_name} on ${dump_machine} via oam ${address} with ${username} and ${password}
    Open Connection         ${address}          alias=${dump_machine}.sctpdump
    Login                   ${username}         ${password}
    Execute Command         ssh ${dump_machine} mkdir -p ${MON_DIR}
    Write                   ssh ${dump_machine} tcpdump -U -s0 -i any ip proto 132 -w ${MON_DIR}/${dump_name}_${dump_machine}_ws_sctp.pcap

Stop sctp dump on ${dump_machine} via oam
    Switch Connection       ${dump_machine}.sctpdump
    Execute Command         ssh ${dump_machine} killall -9 tcpdump
    Close Connection
