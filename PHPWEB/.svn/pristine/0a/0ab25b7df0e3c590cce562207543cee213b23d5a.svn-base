<?php
    // Fill up array with names
    include 'latency_tracing.php';
    conMsql();

    $caseName = $_GET["caseValue"];
    $branchValue = $_GET["branchValue"];

    $arrayDsp = array();
    if ($caseName == "")
    {
        $tempArr['dsp'] = 'no';
        $arrayDsp[0] = $tempArr;
    }
    else
    {
        $exceptionBranch = array('RL55', 'RL45');
        if (in_array($branchValue, $exceptionBranch))
        {
            $parm = $caseName ? "`case`='".$caseName."' and " : "";
            $sql = "select dsp from test_report.cpuload where ".$parm."branch='".$branchValue."' group by dsp";
        }
        else
        {
            $tableName = getTableName($caseName, $branchValue);
            $sql = "select dsp from sct_test_report.".$tableName." where dsp != '' group by dsp";
        }
        
        $arrayDsp = getDsp($sql);
        closeMsql();
    }
    echo json_encode($arrayDsp);
  
?>