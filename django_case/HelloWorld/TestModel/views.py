# -*- coding: utf-8 -*-
from django.http import JsonResponse
# from rest_framework.views import APIView
from django.http import HttpResponse
from django.shortcuts import render
from django.shortcuts import render_to_response
import models

def hello(request):
    return HttpResponse("Hello world ! ")


class class_home():

	def home(self,request):
		print "hello home!"
		context={}
		context.update({"head":"hello home head !"})
		context.update({"title":"hello home title!"})
		context.update({"body":"hello home body!"})
		# return HttpResponse("Home ! ")
		return render(request, 'home.html', context)
class class_testdb():
	# 数据库操作
	def testdb(self,request):
		print "============",request
		test1 = models.Test(name='runoob')
		test1.save()
		return HttpResponse("<p>数据添加成功 as class！</p>")


class class_search():
	"""docstring for class_search"""

	def search_form(self,request):
	    return render_to_response('home.html')
	 
	# 接收请求数据
	def search_get(self,request): 
		print "============",request
		# request.encoding='utf-8'
		if 'q' in request.GET:
			message = 'your search info: ' + request.GET['q']
		else:
			message = 'post the form'
		return HttpResponse(message)

	def search_post(self,request,par): 
		print "============",request,par
		ctx ={}
		if request.POST:
			ctx['rlt'] = request.POST['q']
		return render(request, "home.html", ctx) #(给home.html传参数ctx)

class Class_product():
	"""docstring for ClassName"""
	def product_get(self, request):
	        # 获取参数数据
	        get = request.GET
	        # 获取参数 a
	        a = get.get('a')
	        print(a)
	        # 返回信息
	        d = {
	            'status': 1,
	            'message': 'success',
	            }
	        return JsonResponse(d)