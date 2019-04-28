# -*- coding: utf-8 -*-
"""HelloWorld URL Configuration

The `urlpatterns` list routes URLs to views. For more information please see:
    https://docs.djangoproject.com/en/1.11/topics/http/urls/
Examples:
Function views
    1. Add an import:  from my_app import views
    2. Add a URL to urlpatterns:  url(r'^$', views.home, name='home')
Class-based views
    1. Add an import:  from other_app.views import Home
    2. Add a URL to urlpatterns:  url(r'^$', Home.as_view(), name='home')
Including another URLconf
    1. Import the include() function: from django.conf.urls import url, include
    2. Add a URL to urlpatterns:  url(r'^blog/', include('blog.urls'))
"""


# from rest_framework.routers import DefaultRouter
from django.conf.urls import url
from django.contrib import admin
from . import view # import view also ok!
from TestModel import views


urlpatterns = [
    url(r'^admin/', admin.site.urls),
    url(r'^$', admin.site.urls),
    #url(r'^$', view.hello,name="hello"),#function
    # url(r'^$', view.class_home().home,name="home_fun_in_class"),#class 代表的 view.py的类class_home里边的home函数
    url(r'^testdb$', view.class_testdb().testdb),
    url(r'^search$', view.class_search().search_get),
    url(r'^search_post$', view.class_search().search_post),
    url(r'^product_get$', views.Class_product().product_get),
]

