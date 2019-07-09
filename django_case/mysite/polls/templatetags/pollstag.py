# pollstag.py

from django import template
from django.template import Library

register = template.Library() 


@ register.simple_tag()
def polls_display(*args):
    return "test polls tag " + "  ".join(str(args))