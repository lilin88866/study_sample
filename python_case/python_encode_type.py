# python_encode_type.py

# BytesIO().write((pkt_data,_).encode("utf-8")).getvalue()

import chardet
import chardet
pkt_data = "hhhhhhhhhhh"
print chardet.detect(pkt_data)['encoding']
# ===================
import sys
from io import BytesIO
from io import StringIO

reload(sys)
sys.setdefaultencoding("utf-8")