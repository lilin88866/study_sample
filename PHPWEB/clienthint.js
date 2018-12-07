var rmOptionFlag = 0;
var rmCpuOptionFlag = 0;
var jsArrIndicator = new Array();
var jsData_x = new Array();
var jsData_y = new Array();
var re_PopIdRevision = new Array();
var bakArrChart = new Array();
var caseInfo = new Array();

// get case
function getBranchSelect(branchSelectValue)
{
    staticSwitchbox = 'channel';
    $("#showCase").html('');
    switchbox('channel','channelSelect', 'yes');

    var xmlHttp=GetXmlHttpObject();

    if (xmlHttp==null)
    {
        alert ("Browser does not support HTTP Request");
        return
    }

    var url="getCase.php";
    var str='';
    url=url+"?str="+str+"&branchValue="+branchSelectValue;
    
    url=url+"&sid="+Math.random();

    xmlHttp.onreadystatechange = function(){
        // alert(xmlHttp.readyState+","+xmlHttp.status);
        // alert(xmlHttp.status);
        if (xmlHttp.readyState == 4 && xmlHttp.status == 200)
        {
            var obj=document.getElementById('txtHint');
            obj.options.length = 0;

            var Font=new Object();

            Font = JSON.parse(xmlHttp.responseText);

            if (Font[0].caseName == 'no')
            {
                return 'null';
            }

            for (var i = 0; i < Font.length; ++i)
            {
                var caseName = Font[i].caseName
                obj.options.add(new Option(caseName,caseName));
                caseInfo[i] = caseName;
            }
            obj.selectedIndex = -1;
            // obj.size = obj.options.length > 5 ? 5 : obj.options.length;
        } 
    }
    xmlHttp.open("GET",url,true);
    xmlHttp.send(null);
}

function showCaseName(str)
{
    var obj=document.getElementById('txtHint');
    obj.options.length = 0;
    obj.options.add(new Option("","null"));
    obj.options.add(new Option("","null"));
    for (var i = 0; i < caseInfo.length; ++i)
    {
        var caseValue = caseInfo[i];

        if ((caseValue.toLowerCase()).match(str.toLowerCase()))
        {
            obj.options.add(new Option(caseValue,caseValue));
        }        
    }
    obj.selectedIndex = -1;
    obj.size = obj.options.length > 5 ? 5 : obj.options.length;
}

function getInputSelectNum()
{
    value = $("#inputinfoStar").val() 
    alert(value);
    
}

function showSelectNum () {
    // body...
    var branchSelect = $("#branchSelect").val();

    var selectInputStar = $("#inputinfoStar").val();
    var selectInputEnd = $("#inputinfoEnd").val();

    var dspOrChannelId = $("#selectSwitchBox").children("select").attr("id");
    $("#"+dspOrChannelId).get(0).selectedIndex=0;
    document.getElementById("txtHint").size = 0;
    selectValue = $("#inputinfo").val();

    var url = "getLatency.php";

    if (dspOrChannelId == 'channelSelect')
    {
        url = "getLatency.php";
    }
    else if (dspOrChannelId == 'dspSelect')
    {
        // get inputinfo value
        switchbox('dsp','dspSelect', 'no');
        url = "getCpuLoad.php";
    }

    url = url+"?selectValue="+selectValue+"&branchSelect="+branchSelect+"&sid="+Math.random()+"&selectInputEnd="+selectInputEnd+"&selectInputStar="+selectInputStar;

    var xmlHttpCase=GetXmlHttpObject();
    xmlHttpCase.onreadystatechange = function(){
        if (xmlHttpCase.readyState == 4 && xmlHttpCase.status == 200)
        {
            var ret = new Array();
            var filterValue = "all";
            if(rmOptionFlag == 0)
            {
                $("#txtHint option[value='null']").remove();
                rmOptionFlag = 1;
            }

            ret = xmlHttpCase.responseText.split(';');
            if (ret.length < 3)
            {
                alert("error");
                return;
            }

            parsedLatency(ret);
            getSeriesAndDrawChart(filterValue);        
        }
    }
    xmlHttpCase.open("GET",url,true);
    xmlHttpCase.send(null);
}

function showSelect(selectValue)
{
    $("#txtHint option[value='null']").remove();
    var branchSelect = $("#branchSelect").val();

    var selectInputStar = $("#inputinfoStar").val();
    var selectInputEnd = $("#inputinfoEnd").val();

    bakArrChart  = [];
    if (selectValue.length==0 || selectValue == 'no case')
    { 
        $("#txtHint").html('');
        alert("no case,please input again");
        return;
    }

    var dspOrChannelId = $("#selectSwitchBox").children("select").attr("id");
    $("#"+dspOrChannelId).get(0).selectedIndex=0;
    document.getElementById("txtHint").size = 0;
    $("#inputinfo").val(selectValue);

    var url = "getLatency.php";

    if (dspOrChannelId == 'channelSelect')
    {
        url = "getLatency.php";
    }
    else if (dspOrChannelId == 'dspSelect')
    {
        // get inputinfo value
        switchbox('dsp','dspSelect', 'no');
        url = "getCpuLoad.php";
    }
    url = url+"?selectValue="+selectValue+"&branchSelect="+branchSelect+"&sid="+Math.random()+"&selectInputEnd="+selectInputEnd+"&selectInputStar="+selectInputStar;
    var xmlHttpCase=GetXmlHttpObject();
    xmlHttpCase.onreadystatechange = function(){
        if (xmlHttpCase.readyState == 4 && xmlHttpCase.status == 200)
        {
            var ret = new Array();
            var filterValue = "all";
            if(rmOptionFlag == 0)
            {
                $("#txtHint option[value='null']").remove();
                rmOptionFlag = 1;
            }

            ret = xmlHttpCase.responseText.split(';');
            if (ret.length < 3)
            {
                alert("error");
                return;
            }

            parsedLatency(ret);
            getSeriesAndDrawChart(filterValue);        
        }
    }
    xmlHttpCase.open("GET",url,true);
    xmlHttpCase.send(null);
}

function parsedLatency(ret)
{
    jsArrIndicator.length = 0, jsData_x.length = 0;
    jsData_y.length = 0,re_PopIdRevision.length = 0;
    
    jsArrIndicator = ret[0].replace('["','').replace('"]','').replace(']','').replace('[','').split('","');
    jsData_x = ret[1].replace('["','').replace('"]','').replace(']','').replace('[','').split(',');
    var re_jsData_y = ret[2].replace('{"','').replace('"}','').replace('}','').replace('{','').split('","');
    var i = 0;
    for (i = 0; i < re_jsData_y.length; ++i)
    {
        var t_jsData_y = re_jsData_y[i].split('":"');
        if ( t_jsData_y.length != 2)
        {
            alert("Reselect");
            return;
        }
        var valueX = t_jsData_y[0].valueOf().toString();
        var valueY = t_jsData_y[1].split('_');
        jsData_y[valueX] = [valueY[0],valueY[1]];
    }
}

function getSeriesAndDrawChart(filterValue)
{
    $(document).ready(function() {
        var newSeries = new Array;
        newSeries.length = 0;
        // getSeries(newSeries, filterValue);
        drawChart(newSeries, jsData_x);
        // jsData_y.length = 0;
    });
}

function getSeries(newSeries, filterValue)
{
    var i = 0, seriesIndex = 0;
    var tempSeries = new Array();
    tempSeries.length = 0;
    for (i = 0; i < jsArrIndicator.length; ++i)
    {
        if (filterValue != "all" && (jsArrIndicator[i].indexOf(filterValue) < 0))
        {
            continue;
        }
        var objSeries = new Object();
        objSeries.name = jsArrIndicator[i];
        objSeries.visible = false;
        var keyName = objSeries.name.replace(/[\r\n]/g, "");
        tempSeries[keyName] = objSeries;
    }
    for (var n in bakArrChart)
    {
        if (bakArrChart[n].visible) tempSeries[n] = bakArrChart[n];
    }
    for (var single in tempSeries)
    {
        var j = 0;
        var tName = single;        
        var tVisible = tempSeries[tName].visible;
        var newData = new Array(), modultValue = new Array();
        
        for (j = 0; j < jsData_x.length; ++j)
        {
            var tempX = jsData_x[j];
            var key = tName.toString()+":"+tempX.toString();
            key = key.replace(/[\r\n]/g, "");
            var tempY = jsData_y[key];

            if (tempY != undefined)
            {
                newData[j] = {y:parseFloat(tempY[0]), popId:tempY[1]};
            }
            else
            {
                newData[j] = {y:null, popId:null};
            }
        }
        var JSONObject = {name: tName,data: newData,visible:tVisible};
        newSeries[seriesIndex] = JSONObject;
        seriesIndex++;
    }       
}

function filterSeries(filterValue)
{
    getSeriesAndDrawChart(filterValue);
}

function getVisible(legend)
{
    //-->true,push,-->false,pop
    seriesInfo = new Object();
    seriesInfo.name = legend.name;
    seriesInfo.visible = !legend.visible;

    bakArrChart[seriesInfo.name] = seriesInfo;
}

function GetXmlHttpObject()
{
    var xmlHttpA=null;
    try
    {
        xmlHttpA=new XMLHttpRequest();   // Firefox, Opera 8.0+, Safari
    }
    catch (e)
    {
        // Internet Explorer
        try
        {
            xmlHttpA=new ActiveXObject("Msxml2.XMLHTTP");
        }
        catch (e)
        {
            xmlHttpA=new ActiveXObject("Microsoft.XMLHTTP");
        }
    }
    return xmlHttpA;
}

function switchbox(type, selectId, isCleanInputInfo)
{
    updateCss(type);
    
    var selectInfo = '';
    if (isCleanInputInfo == 'yes')
    {
        $("#inputinfo").val("");
        $("#txtHint").html('');
        document.getElementById("txtHint").size = 0;
    }

    jsArrIndicator.length = 0, jsData_x.length = 0;
    jsData_y.length = 0,re_PopIdRevision.length = 0;

    if (type == 'dsp')
    { 
        selectInfo = "<select id='"+selectId+"' onchange='filterSeries(this.value)' style='width:200px;'  multiple='true'><optgroup label='=== select dsp ==='></optgroup><option value='all' select='selected'>all </option></select>";
    }
    else if (type == 'channel')
    {
        var channel = ['pucch','pusch','srs','prach'];
        selectInfo = "<select id='"+selectId+"' onchange='filterSeries(this.value)' style='width:200px; height:105px'  multiple='true'><optgroup label='=== select channel ==='></optgroup><option value='all' select='selected'>all </option>";
        $.each(channel, function () {
            selectInfo = selectInfo + "<option value='"+this+"'>"+this+"</option>"
        });
        selectInfo = selectInfo + '</select>';
        // selectInfo = "<select id='"+selectId+"' onchange='filterSeries(this.value)'  style='width:200px; height:90px'  multiple='true'><optgroup label='=== select channel ==='></optgroup><option value='all' select='selected'>all </option><option value='pucch'>pucch</option><option value='pusch'>pusch</option><option value='srs'>srs</option></select>";
    }

    $("#selectSwitchBox").html(selectInfo); 
    if (type == 'dsp')
    {
        getDspSelect();
    }
    $("#"+selectId).get(0).selectedIndex = 0;
    if (staticSwitchbox != type)
    {
        $("#showCase").html('');
        $("#showTable").html('');
        showSelectBySwitchbox(type);
        staticSwitchbox = type;

    }
    

}

function showSelectBySwitchbox(switchboxId)
{   
    var branchSelect = $("#branchSelect").val();
    var selectValue = $("#inputinfo").val();


    bakArrChart  = [];
    var dspOrChannelId = $("#selectSwitchBox").children("select").attr("id");
    // alert(dspOrChannelId);
    $("#"+dspOrChannelId).get(0).selectedIndex=0;
    document.getElementById("txtHint").size = 0;
    $("#inputinfo").val(selectValue);

    var url = "getLatency.php";

    if (dspOrChannelId == 'channelSelect')
    {
        url = "getLatency.php";
    }
    else if (dspOrChannelId == 'dspSelect')
    {
        url = "getCpuLoad.php";
    }
    url = url+"?selectValue="+selectValue+"&branchSelect="+branchSelect+"&sid="+Math.random();
    var xmlHttpCaseSwitchbox=GetXmlHttpObject();
    xmlHttpCaseSwitchbox.onreadystatechange = function(){
        if (xmlHttpCaseSwitchbox.readyState == 4 && xmlHttpCaseSwitchbox.status == 200)
        {
            var ret = new Array();
            var filterValue = "all";
            if(rmOptionFlag == 0)
            {
                $("#txtHint option[value='null']").remove();
                rmOptionFlag = 1;
            }

            ret = xmlHttpCaseSwitchbox.responseText.split(';');
            if (ret.length < 3)
            {
                alert("error");
                return;
            }

            parsedLatency(ret);
            getSeriesAndDrawChart(filterValue);        
        }
    }
    xmlHttpCaseSwitchbox.open("GET",url,true);
    xmlHttpCaseSwitchbox.send(null);
}

function updateCss(switchboxId)
{   
    $("ul li a").each(function(index, obj){
        var id = $(obj).attr("id");
        if (id == switchboxId)
        {
            $("#"+id).addClass("swithbox");
        }
        else
        {
            $("#"+id).removeClass("swithbox");
        }        
    }); 
}

function getDspSelect()
{
    var branchValue = $("#branchSelect").val();
    var caseValue = $("#inputinfo").val();

    xmlHttpDsp=GetXmlHttpObject();

    if (xmlHttpDsp==null)
    {
        alert ("Browser does not support HTTP Request");
        return;
    }
    var url="getDsp.php";
    url=url+"?branchValue="+branchValue+"&caseValue="+caseValue;
    url=url+"&sid="+Math.random();
    
    xmlHttpDsp.onreadystatechange = function(){
        if (xmlHttpDsp.readyState == 4 && xmlHttpDsp.status == 200)
        {
            var ret = new Object();
            ret = JSON.parse(xmlHttpDsp.responseText);

            if (ret[0].dsp == 'no')
            {
                $("#showCase").html('');
                $("#showTable").html('');
                return;
            }
            for (var i = 0; i < ret.length; ++i)
            {
                var dspValue = ret[i].dsp;
                $("#dspSelect").append("<option value='"+dspValue+"'>"+dspValue+"</option>");
                $("#dspSelect").css("width","350px");
            }
        } 
    }
    xmlHttpDsp.open("GET",url,true);
    xmlHttpDsp.send(null);   
}

function getSelectSwitchBox()
{
    return $("#selectSwitchBox").children("select").attr("id");
}
