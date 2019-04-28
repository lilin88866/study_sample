# -*- coding: utf-8 -*-
from __future__ import unicode_literals
from django.contrib import admin
from TestModel.models import *
# Register your models here.
# admin.site.register(Test)
# admin.site.register(TestCases)

class TestInline(admin.TabularInline):#使用内联显示，让 Test 附加在 TestCases 的编辑页面上显示
    model = Test 
class TestCasesAdmin(admin.ModelAdmin):#一定是表名Admin(admin.ModelAdmin)
    # fields = ('URL', 'NAME')
    list_display=('NAME', 'URL')#显示表的title
    search_fields = ('NAME', 'URL')
    # inlines = [TestInline] #添加内联显示
    fieldsets = (#设置表显示内容
        ['Main',{
            'fields':('NAME',),
        }],
        ['Advance',{
            'classes': ('collapse',), # CSS
            'fields': ('URL',),
        }]
    )

admin.site.register(TestCases,TestCasesAdmin)
admin.site.register(Test)
admin.site.register(Product)