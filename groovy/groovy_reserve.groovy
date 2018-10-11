#!/bin/sh

function echoHelp()
{
    echo -e "\033[32m\033[1m Reserve environment in cloud or check reserve status. \033[0m"
    echo -e "\033[32m\033[1m Usage: \033[0m"
    echo -e "\033[32m\033[1m   (1) ./reserve.sh [FSMF|FSIH|FZM|FSMR4] \"reason\"  :Reserve certain types of environment. \033[0m"
    echo -e "\033[32m\033[1m   (2) ./reserve.sh 10.68.184.XX \"reason\"     :Reserve a certain IP of environment. \033[0m"
    echo -e "\033[32m\033[1m   (3) ./reserve.sh info                      :Check reserve status for all environments. \033[0m"
    echo -e "\033[32m\033[1m   (4) ./reserve.sh mine                      :Check environments reserved by yourself. \033[0m"
    echo -e "    "
    exit 0
}

username="`whoami`"

function reserveInfo()
{
    groovy_script_info='
    import jenkins.*
    import jenkins.model.*
    import hudson.*
    import hudson.model.*

    for (aSlave in hudson.model.Hudson.instance.slaves)
    {
        label = aSlave.labelString
        if (label.count("CLOUD")==1)
        {
            if (!aSlave.getComputer().isOffline())
            {
                if(aSlave.getComputer().countBusy()==0)
                {
                    println "$aSlave.nodeName is online and free."
                }
                else
                {
                    println "$aSlave.nodeName is online and busy."
                }
                
            }
            else
            {
                
                offlineCause = aSlave.getComputer().getOfflineCause().toString()
                println "$aSlave.nodeName is offline: $offlineCause."
            }
      }
    }
    println "    "
    '
    curl -d "script=$groovy_script_info" http://10.140.161.15:8080/scriptText
}

function myReserve()
{
    groovy_script_mine='

    import jenkins.*
    import jenkins.model.*
    import hudson.*
    import hudson.model.*

    for (aSlave in hudson.model.Hudson.instance.slaves)
    {
        label = aSlave.labelString
        if (label.count("CLOUD")==1)
        {
            if (aSlave.getComputer().isOffline())
            {
                offlineCause = aSlave.getComputer().getOfflineCause().toString()
                if (offlineCause.contains("Reserved by"))
                {
                    userreserve = offlineCause.split("Reserved by|at ")[1].trim()
                    if (userreserve == "'$username'")
                    {
                        println "$aSlave.nodeName is offline: $offlineCause."
                    }
                }
            }
        }
    }
    println "    "

    '
    curl -d "script=$groovy_script_mine" http://10.140.161.15:8080/scriptText
}

function reserveType()
{
    type="$1"
    reason="$2"
    groovy_script_type='
    import jenkins.*
    import jenkins.model.*
    import hudson.*
    import hudson.model.*

    def numberNodes = 0
    def numberOfflineOrBusyNodes = 0

    for (aSlave in hudson.model.Hudson.instance.slaves) 
    {
        label = aSlave.labelString
        if ((label.count("CLOUD")==1).and(label.count("'${type}'")==1)) 
        {
            numberNodes ++
            if(aSlave.getUserId()=="matlab")
            {
                numberOfflineOrBusyNodes ++
                continue
            }
            if (!aSlave.getComputer().isOffline()) 
            {           
                //Make sure that the slave busy executor number is 0.
                if(aSlave.getComputer().countBusy()==0)
                {
                    def now = new Date()
                    if (aSlave.nodeProperties.getAll(hudson.slaves.EnvironmentVariablesNodeProperty.class) != [])
                    {
                        ip = aSlave.getNodeProperties()[0].getEnvVars().PDU_IP
                        if (ip != null)
                        {
                            if("'$reason'".toLowerCase().count("matlab")==1)
                            {
                                aSlave.setUserId("matlab")
                            }
                            else
                            {
                                aSlave.getComputer().cliOffline("Reserved by '$username' at $now, reason: '$reason'")
                            }
                            println "You can use: $ip !"
                            println "    "
                            return
                        }
                    }
                }
                else
                {
                    numberOfflineOrBusyNodes ++
                }
            }
            else
            {
                numberOfflineOrBusyNodes ++
            }
      }
    }

    if (numberNodes == numberOfflineOrBusyNodes) 
    {
        println "No environment is available, please wait!"
        println "    "
    }

    '
    curl -d "script=$groovy_script_type" http://10.140.161.15:8080/scriptText
}

function reserveIP()
{
    type="$1"
    reason="$2"
    groovy_script_ip='
    import jenkins.*
    import jenkins.model.*
    import hudson.*
    import hudson.model.*

    def numberNodes = 0
    def numberNotFoundNodes = 0

    for (aSlave in hudson.model.Hudson.instance.slaves) 
    {
        node = aSlave.nodeName
        numberNodes ++
        label = aSlave.labelString
        if (aSlave.nodeProperties.getAll(hudson.slaves.EnvironmentVariablesNodeProperty.class) != [])
        {
            pdu_ip = aSlave.getNodeProperties()[0].getEnvVars().PDU_IP
            if (pdu_ip == "'${type}'")
            {
                if (label.count("CLOUD")==1)
                {
                    if(label.count("FZM")==1)
                    {
                        println "Please contact with Ruby to reserve FZM!"
                        println "    "
                        return
                    }
                    if(aSlave.getUserId()=="matlab")
                    {
                        println "$pdu_ip is busy!"
                        println "    "
                        return   
                    }
                    if(!aSlave.getComputer().isOffline())
                    {
                        if(aSlave.getComputer().countBusy()==0)
                        {
                            if("'$reason'".toLowerCase().count("matlab")==1)
                            {
                                aSlave.setUserId("matlab")
                            }
                            else
                            {
                                def now = new Date()
                                aSlave.getComputer().cliOffline("Reserved by '$username' at $now, reason: '$reason'")
                            }
                            println "You can use: $pdu_ip !"
                            println "    "
                            return
                        }
                        else
                        {
                            println "$pdu_ip is busy!"
                            println "    "
                        }
                    }
                    else
                    {
                        println "$pdu_ip is busy!"
                        println "    "
                    }
                }
                else
                {
                    println "You can not reserve $pdu_ip as $pdu_ip is not in cloud!"
                    println "    "
                }
                return
            }
            else
            {
                numberNotFoundNodes ++
            }
        }
        else
        {
            numberNotFoundNodes ++
        }
    }

    if (numberNodes == numberNotFoundNodes) 
    {
        println "Please check whether the environment is exist!"
        println "    "
    }

    '
    curl -d "script=$groovy_script_ip" http://10.140.161.15:8080/scriptText
}

if [ $# = 1 ] ;then
    if [[ "$@" = "info" ]]; then
        reserveInfo
    elif [[ "$@" = "mine" ]]; then
        myReserve
    else
        echoHelp
    fi
elif [ $# = 2 ]; then
    type="`echo $1|tr a-z A-Z`"
    reason="`echo $2`"
    if [[ "$type" = "FSMF" || "$type" = "FSIH" || "$type" = "FSMR4" ]]; then
        reserveType $type "`echo $reason`"
    elif [[ "$type" = "FZM" ]]; then
        echo "Please contact with Ruby to reserve FZM!"
        echo "    "
    elif [[ "`echo $type | awk -F '.' '{print $1$2$3}'`" = "1068184" ]]; then
        reserveIP $type "`echo $reason`"
    else
        echoHelp
    fi
else
    echoHelp
fi
