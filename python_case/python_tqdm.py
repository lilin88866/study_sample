#coding=utf-8
# 方法1：
import time
from tqdm import tqdm  

for i in tqdm(range(100)):  
    time.sleep(0.01)

# 方法2：
import time
from tqdm import trange

for i in trange(100):
    time.sleep(0.01) 

# 可以为进度条设置描述：

import time
from tqdm import tqdm

pbar = tqdm(["a", "b", "c", "d"])  
for char in pbar:  
    # 设置描述
    pbar.set_description("Processing %s" % char)
    time.sleep(1)

