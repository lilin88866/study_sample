from django.shortcuts import render
from django.shortcuts import render_to_response
# Create your views here.
from .models import *
from polls.models import Choice,Question


def display_table(request,table_name):
	ims_info=""
	if table_name in ["ims","#"]:
		ims_info = ims.objects.all()
	if table_name == 'choice':
		ims_info = Choice.objects.all()
	if table_name == 'question':
		ims_info = Question.objects.all()
	boot_data=[]
	# boot_data = [[x for x in item.values()] for item in ims_info.values()  ]
	boot_data = [item for item in ims_info.values()]
	print (boot_data)

	return render_to_response("ims.html",{"ims_table_obj":ims_info,"table_name":table_name, "boot_data":boot_data})

