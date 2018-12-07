
<?php
    include 'latency_tracing.php';
    conMsql();

    // $arrayModule = array("TRUNK","REC1","REC2","DEC","CHA","I_INTERFACE","COMMON","MT","MT_PHY","SCT","TSW","ECL");
    $caseName = $_GET["selectValue"];
    $branchSelectValue = $_GET["branchSelect"];
    // $dsp = $_GET["dsp"];
    $exceptionBranch = array('RL55', 'RL45');
    if (in_array($branchSelectValue, $exceptionBranch))
    {
        $tableName = "cpuload";
    }
    else
    {
        $tableName = getTableName($caseName, $branchSelectValue);
    }
    $arrVersionPopId = getVersionPopId($caseName,$branchSelectValue, $tableName, "cpuload",0,60);
    $arrCpu = getCpuFromCpuload($branchSelectValue, $caseName, $tableName);

    $arrCpuLoad=getCpuLoad(implode(',',$arrVersionPopId[1]), $caseName, $branchSelectValue, $tableName);
    closeMsql();
    $i = 0;
    $data_y = '';
    foreach ($arrCpuLoad as $key => $value) {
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
    echo json_encode($arrCpu).";".json_encode($data_x).";".json_encode($data_y);
?>