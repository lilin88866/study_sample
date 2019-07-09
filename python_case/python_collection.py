# python_collection.py
#coding=utf-8

from collections import namedtuple
Point = namedtuple('Point', ['x', 'y'])
p = Point(1, 2)
print (p.x,p.y,p)


from collections import deque
q = deque(['a', 'b', 'c'])
q.append('x')
q.appendleft('y')
q_append = namedtuple("Q_append",q)
q_append(1,2,3,4,5)
print (q,q_append.a)
