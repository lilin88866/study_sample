<?php
    include 'latency_tracing.php';
    conMsql();

    // $arrayModule = array("TRUNK","REC1","REC2","DEC","CHA","I_INTERFACE","COMMON","MT","MT_PHY","SCT","TSW","ECL");
    $caseName = $_GET["selectValue"];

    $selectInputEnd = $_GET["selectInputEnd"];
    $selectInputStar = $_GET["selectInputStar"];
    $branchSelectValue = $_GET["branchSelect"];
    $exceptionBranch = array('RL55', 'RL45');
    // echo $selectInputEnd;
    // echo $selectInputStar;
    if ($selectInputEnd ==null) {
        # code...
        $selectInputEnd = 60;
    }
    if ($selectInputStar == null) {
        # code...
        $selectInputStar = 0;
    }

    if (in_array($branchSelectValue, $exceptionBranch))
    {
        $tableName = "latency";
    }
    else
    {
        $tableName = getTableName($caseName, $branchSelectValue);
    }

    $arrVersionPopId = getVersionPopId($caseName, $branchSelectValue, $tableName, "latency",$selectInputStar,$selectInputEnd);
    $arrIndicator = getIndicator($branchSelectValue, $caseName, $tableName);

    $arrLatency=getLatency(implode(',',$arrVersionPopId[1]), $caseName, $branchSelectValue, $tableName);
    closeMsql();
    $i = 0;
    $data_y = '';
    foreach ($arrLatency as $key => $value) {
        $data_x[$i] = $key;
        $popId = $arrVersionPopId[0][$key];
        if ($popId == '')
        {
            $popId = "no popId";
        }
        foreach ($value as $t_indicator=>$t_latency) {
            $indicatorLatency = $t_indicator.":".$key;
            $data_y[$indicatorLatency] = $t_latency."_".$popId;
        }
        $i += 1;
    }
    echo json_encode($arrIndicator).";".json_encode($data_x).";".json_encode($data_y);
?>