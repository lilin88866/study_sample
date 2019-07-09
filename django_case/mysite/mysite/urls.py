"""mysite URL Configuration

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
from django.conf.urls import url,include
from django.contrib import admin
from polls import views
from ims import views
import polls
import ims
urlpatterns = [
    # url(r'^admin/', admin.site.urls),
    # url(r'^polls/',include('polls.urls')),
    # url(r'^vote/',views.vote, name='vote'),
    # url(r'^vote/',views.vote, name='vote'),
    # url(r'',views.current_datetime, name='current_datetime'),
    # url(r'^current_datetime1',views.current_datetime1, name='current_datetime1'),
    # url(r'^base_extend',views.base_extend, name='base_extend'),
    url(r'^display_from',polls.views.display_from, name='display_from'),
    url(r'^search_form?search(.*)?$',polls.views.search_form),
    url(r'^contact',polls.views.contact),
    # use bootstrap
    url(r'^display_table/(.*)$',ims.views.display_table),
    url(r'^test_post$',ims.views.test_post),
    # upload file
    url(r'^upload$',ims.views.upload),
    url(r'^upload_by_modle$',ims.views.upload_by_modle),
    # edit and change db
    url(r'^display/edit/(\d+)/$',ims.views.edit,name="edit"),
    url(r'^display/deleted/(\d+)/$',ims.views.deleted,name="deleted"),
    url(r'^display$',ims.views.display,name="display"),
    url(r'^setEmail$',ims.views.setEmail,name="setEmail"),
    url(r'display_tags',polls.views.display_tags)

]
