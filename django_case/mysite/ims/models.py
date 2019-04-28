from django.db import models

# Create your models here.
class ims(models.Model):
	"""docstring for ims"""
	par_name = models.CharField(max_length=200,default="lilin")
	origin = models.CharField(max_length=200,default="lilin")
	current = models.CharField(max_length=200,default="lilin")
	