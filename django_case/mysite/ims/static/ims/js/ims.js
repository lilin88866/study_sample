// window.onload=function(){
//   table_modle("ims");

// }
// datas=[{'id': 1, 'par_name': 'aa', 'origin': 'aa', 'current': 'aa1'}, {'id': 2, 'par_n
// ame': 'bb', 'origin': 'bb', 'current': 'bb1'}, {'id': 3, 'par_name': 'cc', 'orig
// in': 'cc', 'current': 'cc1'}, {'id': 4, 'par_name': 'dd', 'origin': 'dd', 'curre
// nt': 'dd1'}]
function table_modle(table_id,datas) {

	$("#"+table_id).bootstrapTable({
      striped: true,
      method: 'get',
      pagination: true,
      dataType:"json",
      idField:"id",
      pageSize: 2,
      pageList:[1,2,3,4,5,10,20,30],
      smartDisplay:false,
      pageNumber:1,
      search: true,
      clickToSelect: true,
      maintainSelected:true,
      showRefresh: false,

      data:datas,
		columns: [{checkbox:true,visible:true},
		{field:"id",title: 'id',},
		{field:"par_name",title: 'par_name1',},
		{field:"origin",title: 'origin',},
		{field:"current",title: 'current',},

		],
    });  
}


function test_post_js(){
alert(1)
	data= {'id': 6, 'par_name': 'aa', 'origin': 'aa', 'current': 'aa1'}
	$.ajax({
	  type: 'POST',
	  url: 'test_post',
	  data: data,
	  dataType: 'json',
	  success: success,
	  
	});
}

function td_deleted(url,Choice_id){
	// url = window.location.href
	// alert(url)
	alert(Choice_id)
	$.ajax({
        url: url+"/deleted/"+Choice_id+"/",
        type: "POST",
        success: function(e){
        	alert("success")
        },
    });
}