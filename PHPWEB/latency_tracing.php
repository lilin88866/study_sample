<?php
    //include 'drawChart.js';

    // CONNECT MYSQL
    function conMsql()
    {
        // $connect=mysql_connect("10.68.184.85","root","root");
        $connect=mysql_connect("10.106.213.130:3308","root","root");
        // $db=mysql_select_db("sct_test_report",$connect);
        // if(!$connect || !$db)
        if (!$connect)
        {
            echo "Mysql Connect Error! or no such database !";
            return -1;
        }
        return 0;
    }

    function freeResult($result)
    {
        mysql_free_result($result);
    }

    function closeMsql()
    {
        mysql_close();
    }

    // GET LATENCY INFO
    function getPopId($caseName,$branchSelectValue,$tableName)
    {
        if (count($caseName) == 0 || $caseName == 'no case')
            return;
        $sql = "select pop_id from ".$tableName." where `case` = '".$caseName."' and branch='".$branchSelectValue."' group by pop_id ORDER by pop_id desc  limit 0,60";
        $result = mysql_query($sql);
        $i = 0;
        while($rs=mysql_fetch_object($result))
        {
            $arrPopId[$i] = $rs->pop_id;
            $i += 1;
        }
        freeResult($result);
        if (isset($arrPopId))
            return $arrPopId;
        else
            return;
    }

    // get version
    function getVersionPopId($caseName, $branchSelectValue, $tableName, $flag,$selectStart,$selectEnd)
    {
        if (count($caseName) == 0 || $caseName == 'no case')
            return;
        $exceptionBranch = array('latency', 'cpuload');
        $sqldsp = " and dsp = ''";
        if ($flag == 'cpuload')
        {
            $sqldsp = " and dsp != ''";
        }
        $span = $selectEnd - $selectStart;
        if (in_array($tableName, $exceptionBranch))
        {
            $sql = "select t1.`revision` rev, t2.pop_id popId from test_report.revision t1, test_report.".$tableName." t2 where t1.pop_id = t2.pop_id and t1.module = t2.branch and t2.`case` = '".$caseName."' and t2.branch='".$branchSelectValue."' group by t1.`revision` ORDER by t1.`revision` desc  limit ".$selectStart.",".$span."";
        }
        else
        {
            $sql = "select `revision` rev, max(pop_id) popId from sct_test_report.".$tableName." where branch='".$branchSelectValue."'".$sqldsp."group by revision ORDER by revision desc  limit ".$selectStart.",".$span."";
        }

        $i = 0;
        // echo $sql;
        $result = mysql_query($sql);
        while($rs=mysql_fetch_object($result))
        {
            $arrRevPopId[$rs->rev] = $rs->popId;
            $popId[$i++] = $rs->popId;
        }

        freeResult($result);
        $ret = array();
        $ret[] = $arrRevPopId;
        $ret[] = $popId;
        if (isset($arrRevPopId))
            return $ret;
        else
            return;

    }

    function getTableName($caseName, $branchSelectValue)
    {
        $sql = "select tablename from sct_test_report.case_index where casename='".$caseName."' and branch='".$branchSelectValue."'";
        $result = mysql_query($sql);
        while($rs=mysql_fetch_object($result))
        {
            return $rs->tablename;
        }

        return -1;
    }

    function getIndicator($branchSelectValue, $caseName, $tableName)
    {
        if ($tableName == 'latency')
        {
            $sql = "select indicator from test_report.".$tableName." where branch= '".$branchSelectValue."' and `case`='".$caseName."' group by indicator";
        }
        else
        {
            $sql = "select cpuload_latency indicator from sct_test_report.".$tableName." where branch= '".$branchSelectValue."' and dsp='' group by cpuload_latency";
        }

        $result = mysql_query($sql);
        $i = 0;
        while($rs=mysql_fetch_object($result))
        {
            $arrIndicator[$i] = $rs->indicator;
            $i += 1;
        }
        freeResult($result);
        return $arrIndicator;
    }

        // GET CPULOAD INFO
    function getCpuFromCpuload($branchSelectValue, $caseName, $tableName)
    {
        if ($tableName == 'cpuload')
        {
            $sql = "select CONCAT(dsp,'.',cpu) cpuName from test_report.cpuload
            where branch= '".$branchSelectValue."' and `case` = '".$caseName."'
            and cpu REGEXP 'maxCpuLoad|minCpuLoad|cpuLoad' group by cpuName";
        }
        else
        {
            $sql = "select CONCAT(dsp,'.',cpuload_latency) cpuName from sct_test_report.".$tableName."
            where branch='".$branchSelectValue."' and dsp!=''
            and cpuload_latency REGEXP 'maxCpuLoad|minCpuLoad|cpuLoad' group by cpuName";
        }

        $result = mysql_query($sql);
        $i = 0;
        while($rs=mysql_fetch_object($result))
        {
            $arrCpu[$i] = $rs->cpuName;
            $i += 1;
        }
        freeResult($result);
        return $arrCpu;
    }

    function getLatency($arrPopId, $caseName, $branchSelectValue, $tableName)
    {
        if ($tableName == 'latency')
        {
            $sql = "select t1.`revision` rev,t2.indicator,t2.latency val from test_report.revision t1, test_report.latency t2 where t1.pop_id=t2.pop_id and t1.pop_id in (".$arrPopId.") and  t2.`case` = '".$caseName."' and t2.branch='".$branchSelectValue."' order by t1.`revision`";
        }
        else
        {
            $sql = "select `revision` rev, cpuload_latency indicator, value val from sct_test_report.".$tableName." where pop_id in (".$arrPopId.") and branch='".$branchSelectValue."' and dsp='' order by `revision`";
        }

        $result = mysql_query($sql);

        while($rs=mysql_fetch_object($result))
        {

            $revisionNum = $rs->rev;
            $indicator = $rs->indicator;
            $latency = $rs->val;
            $arr[$revisionNum][$indicator] = $latency;
        }

        freeResult($result);
        //closeMsql();
        return $arr;
    }

    function getPopIdRevision($arrPopId, $branchSelectValue)
    {
        $sql = "select pop_id, `revision` as re from revision where pop_id in (".implode(",", $arrPopId).") and module='".$branchSelectValue."' group by pop_id order by pop_id desc";
        $i = 0;
        $result = mysql_query($sql);
        while ($rs = mysql_fetch_object($result))
        {
            $popId = $rs->pop_id;
            $revision = $rs->re;
            $arr[$popId] = $revision;
        }
        freeResult($result);
        return $arr;
    }

    function showRevision($arrayModule, $arrPopId)
    {
        $arrayLen = count($arrayModule);
        $arr["PopId"] = implode(":", $arrayModule);
        $sqlCase = '';
        foreach ($arrayModule as $key => $value) {
            if ($sqlCase)
                $sqlCase = $sqlCase.","."Sum(Case When module='".$value."' Then revision END)As `".$value."`";
            else
                $sqlCase = "Sum(Case When module='".$value."' Then revision END)As `".$value."`";
        }
        $sql = "select pop_id,".$sqlCase." from `revision` where pop_id in (".implode(",", $arrPopId).") group by pop_id order by pop_id desc";
        $result = mysql_query($sql);
        while ($row = mysql_fetch_row($result))
        {
            $arr[$row[0]] = implode(":", array_slice($row, 1));
        }
        return $arr;
    }

    function showRevision1($arrayModule, $arrPopId)
    {
        $arrayLen = count($arrayModule);
        echo '<table border="1">';
        echo "<tr>";
        for ($i = 0; $i < $arrayLen; ++$i)
        {
            echo "<td>";
            echo $arrayModule[$i];
            echo "</td>";
        }
        echo "</tr>";
        foreach ($arrPopId as $key => $pop_id) {
            echo "<tr>";
                echo "<td>";
                    echo "$pop_id";
                echo "</td>";
                for ($i = 1; $i <$arrayLen; ++$i)
                {
                    $module = $arrayModule[$i];
                    $revision = getRevision($pop_id, $module);
                    echo "<td>";
                    echo "$revision";
                    echo "</td>";
                }
            echo "</tr>\n";
        }
        echo '</table>';
        //closeMsql();
    }

    function getRevision($pop_id, $module)
    {
        $sql="select `revision` as re from `revision` where pop_id = ". $pop_id ." and module = '". $module ."'";
        $result=mysql_query($sql);
        $rev = "no revision";
        while($rs=mysql_fetch_object($result))
        {
            $rev = $rs->re;
        }
        freeResult($result);
        return $rev;
    }
    function get_case_name1($sqlPara)
    {
        $case="select `case` as casename from `latency` ".$sqlPara." GROUP BY casename";
        $result=mysql_query($case);
        $i = 0;

        while($rs=mysql_fetch_object($result))
        {
            $arrayCase[$i] = $rs->casename;
            $i += 1;
        }
        freeResult($result);
        #return $arrayCase;
        echo $arrayCase;
    }

    function getP_id()
    {
        $pop_id="select pop_id from `revision` group by pop_id";
        $result=mysql_query($pop_id);
        return $result;
    }

    function getCpuLoad($arrPopId, $caseName, $branchSelectValue, $tableName)
    {
        if ($tableName == 'cpuload')
        {
            $sql = "select t1.`revision` rev,CONCAT(dsp,'.',cpu) cpuName,t2.cpuload val,t2.dsp
                    from test_report.revision t1, test_report.cpuload t2
                    where t2.`case` = '".$caseName."' and t1.pop_id in (".$arrPopId.") and t1.pop_id=t2.pop_id
                    and branch='".$branchSelectValue."' order by `revision`";
        }
        else
        {
            $sql = "select `revision` rev, CONCAT(dsp,'.',cpuload_latency) cpuName, value val, dsp
            from sct_test_report.".$tableName."
            where pop_id in (".$arrPopId.") and branch='".$branchSelectValue."' and dsp !='' order by `revision`";
        }

        $result = mysql_query($sql);
        // $i = 0;
        // $arrPop = array();
        while($rs=mysql_fetch_object($result))
        {
            $revisionNum = $rs->rev;
            $cpu = $rs->cpuName;
            $cpuload = $rs->val;
            $arr[$revisionNum][$cpu] = $cpuload;
            // $popNum = $rs->popId;

            // $key = $revisionNum.":".$revisionNum;

            // $val = $cpuload.":".$popNum;
            // if (array_key_exists($key, $arrPop))
            // {
            //     if ($popNum > $arrPop[$key])
            //     {
            //         $arr[$revisionNum][$cpu] = $cpuload;
            //         $arrPop[$key] = $popNum;
            //     }
            // }
            // else
            // {
            //     $arrPop[$key] = $popNum;
            //     $arr[$revisionNum][$cpu] = $cpuload;
            // }
        }

        freeResult($result);
        //closeMsql();
        return $arr;
    }

    function getDsp($sql)
    {
        $result=mysql_query($sql);
        $arrayDsp = array();
        $i = 0;
        while($rs=mysql_fetch_object($result))
        {
            $tempArr['dsp'] = $rs->dsp;
            $arrayDsp[$i] = $tempArr;
            $i += 1;
        }

        if(0 == count($arrayDsp))
        {
            $tempArr['dsp'] = 'no';
            $arrayDsp[0] = $tempArr;
        }

        freeResult($result);
        return $arrayDsp;
    }
?>