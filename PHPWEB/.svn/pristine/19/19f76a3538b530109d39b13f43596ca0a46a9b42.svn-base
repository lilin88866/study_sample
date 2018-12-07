
//document.write("<script src=js/highcharts.js></script>");
function drawChart(newSeries, jsData_x)
{
    var title = 'latency tracing server', yTitle = 'latency';
    stepspan = 1;
    if (getSelectSwitchBox() == 'dspSelect')
    {
        title = 'cpuload tracing server';
        yTitle = 'cpuload';
    }

    if (jsData_x.length <61) {
        stepspan = 1;
    } else{
        stepspan = Math.floor(jsData_x.length/20);
    };
    var chart = createLineChart('showCase', newSeries, jsData_x,yTitle,stepspan);
    chart.setTitle({ text: title});
    chart.tooltip.options ={formatter: function() {
                    var s = '<b>'+'version:'+this.x;
                    $.each(this.points, function(i, point) {
                        if (i == 0)
                            s += '<br/>'+'popId:'+point.point.popId;
                        s += '<br/>'+ point.series.name +': '+ point.point.y;
                    });
                    return s;
             }}
    return chart;    
}

function createLineChart(char_container, newSeries, jsData_x,yTitle,stepspan)
{

    // if (jsData_x.length > 60){jsData_x = null;};
    Highcharts.setOptions(Lineoptions);
    chart = new Highcharts.Chart({
        chart: {
            renderTo: char_container,
            marginTop: 80,
            type: 'line',
            zoomType: 'xy',
            height: 500
            // width: 1000
        },
        xAxis: {
            categories: jsData_x,
            labels: {
                // enabled:false,
                step:stepspan,
                rotation: -45,
                align: 'right',
                style: {
                    fontFamily: 'Helvetica'
                }
            },
            minRange:60,
            title: {
                enabled: true,
                text: 'version',
                style: {
                    fontWeight: 'normal'
                }
           }
           // allowDecimals:false,
           // gridLineWidth :0
        },
        yAxis: {
            //tickInterval: 0.05,
            //max: 2,   
            // min: 0,
            startOnTick: false,
            labels: {
                formatter: function() {

                    return this.value;
                }
            },
            title: {
                text: yTitle
            }
        },
        tooltip: {
             shared: true
        },
        legend: { 
            layout: 'vertical',  
            align: 'right',  
            verticalAlign: 'middle'
        },
        series:newSeries
    });

    return chart;
}
var Lineoptions = {
    title: {
        margin: 30
    },
    
    plotOptions: {
        series: {
            dataLabels: {
             formatter: function() {
                     return this.y;
               }
            },
            events: {
                // click: function(e) {
                //         setColors(e.point.category);
                // },
                legendItemClick: function(event) {
                    getVisible(this);
                }
           }
        }
    },
    credits:{
        enabled:false
    }
};
