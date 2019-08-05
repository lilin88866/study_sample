python_list_dixt_sort.py


#dict

#用lambda表达式来排序，更灵活：
sorted(dict.items(), lambda x, y: cmp(x[1], y[1]))
#降序
sorted(dict.items(), lambda x, y: cmp(x[1], y[1]), reverse=True)


fail_case_items=sorted(fail_case_dict.items(), key=lambda x:x[0], reverse=True)
fail_case_items=sorted(fail_case_dict.items(), key=lambda x:x[0])