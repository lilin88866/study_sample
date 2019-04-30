from django.db import models
from django import forms

# Create your models here.
class ims(models.Model):
	"""docstring for ims"""
	par_name = models.CharField(max_length=200,default="lilin")
	origin = models.CharField(max_length=200,default="lilin")
	current = models.CharField(max_length=200,default="lilin")
	def __str__(self):
		return self.par_name,self.origin
	
class Form(models.Model):

	user = forms.CharField()
	pwd = forms.CharField()
	
from django.forms import fields
class UploadForm(forms.Form):
    user = fields.CharField()
    img = fields.FileField()