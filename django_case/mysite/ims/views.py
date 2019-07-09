from django.shortcuts import render
from django.shortcuts import render_to_response
from django.shortcuts import HttpResponse
# Create your views here.
from .models import *
from polls.models import Choice,Question
import json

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
	# print (boot_data)

	return render_to_response("ims.html",{"ims_table_obj":ims_info,"table_name":table_name, "boot_data":boot_data})

def test_post(request):

	if request.method=="POST":
		print ("====================================")
		f = Form(request.POST)
		# ims.objects.create(par_name='foo',origin="pwda", current= "ppp")
		obj = ims.objects.all()
		# obj = ims.objects.values("par_name")
		# obj = ims.objects.all.extra(select={"par_name":par_name}) XXX
		print (obj)
		req_body=request.body
		for x in request.POST:
			print(x)
		print(request.POST.values)

	return render_to_response("form.html",{"p":"test_post","req_body":request.POST})


def UploadFile(request):
    uf = AssetForm.FileForm(request.POST,request.FILES)
    if uf.is_valid():
            upload = models.UploadFile()
            upload.userid = 1
            upload.file = uf.cleaned_data['ExcelFile']
            upload.save()
            
            print (upload.file)
    return render_to_response("upload.html")

def upload(request):
	if request.method == 'GET':
		return render_to_response('upload.html')
	elif request.method == 'POST':
		import os
		print (os.getcwd())
		obj = request.FILES.get('uploadfile')
		f = open(os.path.join('static/uploadfold',obj.name),'wb')
		print (f)
		for line in obj.chunks():
			f.write(line)
		f.close()
		return HttpResponse('upload success')

def upload_by_modle(request):
    if request.method == 'GET':
        return render(request,'upload.html')
    else:

        user = request.POST.get('user')
        img  = request.FILES.get('img')

        print(img.name)
        print(img.size)
        f = open("static/uploadfold/"+img.name,'wb')
        for line in img.chunks():
            f.write(line)
        f.close()
        return render_to_response('upload.html',{"img":img.name})


def display(request):
	obj_info = Choice.objects.all()
	print (obj_info)
	boot_data=[]
	boot_data = [item for item in obj_info.values()]
	print (boot_data)
	if request.method == 'GET':
		return render_to_response("edit.html",{ "boot_data":boot_data,"obj_info":obj_info})
	else:
		try:
			return HttpResponse("1")
		except:
			print ("fail")
def edit(request,choice_id):
	print ("------------------",choice_id)
	Choice.objects.filter(id=choice_id).update(choice_text="testesttetset")
	obj_info = Choice.objects.all()
	# print (obj_info)
	boot_data=[]
	boot_data = [item for item in obj_info.values()]
	# print (boot_data)
	if request.method == 'GET':
		return render_to_response("edit.html",{ "boot_data":boot_data,"obj_info":obj_info})


def deleted(request,choice_id):
	print ("------------------",choice_id)
	Choice.objects.filter(id=choice_id).update(choice_text="testesttetset")
	obj_info = Choice.objects.all()
	boot_data=[]
	boot_data = [item for item in obj_info.values()]

	return render_to_response("edit.html",{ "boot_data":boot_data,"obj_info":obj_info})

from django.conf import settings
from django.core.mail import EmailMultiAlternatives
def setEmail(request):
    

    subject,form_email,to = 'hello','lin.2.li@nokia-sbell.com','lin.2.li@nokia-sbell.com'
    text_content = 'This is an important message'
    html_content = u'<b>llll</b><a href="http://www.baidu.com">http:www.baidu.com</a>'
    msg = EmailMultiAlternatives(subject,text_content,form_email,[to])
    msg.attach_alternative(html_content, 'templates/mail.html')
    msg.attach_file('./ims/templates/mail.html')
    msg.send()
        


    return render_to_response('mail.html')