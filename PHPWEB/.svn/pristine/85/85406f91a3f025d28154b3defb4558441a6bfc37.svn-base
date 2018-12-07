<?php
  // Fill up array with names
  include 'latency_tracing.php';
  conMsql();
  $str=$_GET["str"];
  $branchValue=$_GET["branchValue"];

  $exceptionBranch = array('RL55', 'RL45');
  
  if (in_array($branchValue, $exceptionBranch))
  {
    $case = " select `case` as casename from test_report.latency where branch = '".$branchValue."' GROUP BY casename UNION select `case` as casename from test_report.cpuload where branch = '".$branchValue."' GROUP BY casename";
  }
  else
  {
    $case = "select casename from sct_test_report.case_index where branch = '".$branchValue."' group by casename";
  }

  $result=mysql_query($case);
  $i = 0;
  $arrayCase = array();
  while($rs=mysql_fetch_object($result))
  {
      $tempArr['caseName'] = $rs->casename;
      $arrayCase[$i] = $tempArr;  
      $i += 1;
  }

  if(0 == count($arrayCase))
  {
    $tempArr['caseName'] = 'no';
    $arrayCase[0] = $tempArr;
  }

  freeResult($result);
  closeMsql();
  echo json_encode($arrayCase);
?>