# -*- coding: utf-8 -*-
from __future__ import unicode_literals
from rest_framework import serializers
from django.db import models

# Create your models here.
class Test(models.Model):
	name = models.CharField(max_length=20)
	URL=models.ForeignKey("TestCases")#URL 作为TestCases的外键的定义方式
	def __unicode__(self):

		return self.name
# 以上的类名代表了数据库表名，且继承了models.Model，类里面的字段代表数据表中的字段(name)，数据类型则由CharField（相当于varchar）、DateField（相当于datetime）， max_length 参数限定长度。

class TestCases(models.Model):
	"""docstring for TestCase"""

	NAME=models.CharField(max_length=20)
	URL=models.CharField(max_length=20)

class Product(models.Model):
	"""docstring for Product"""
	
	created = models.DateTimeField(auto_now_add=True)
	name = models.CharField(max_length=100, default='')
	describe = models.CharField(max_length=500, default='')
	price = models.FloatField()
	isDelete = models.BooleanField(default=False)



