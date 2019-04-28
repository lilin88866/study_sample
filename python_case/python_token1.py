# python_token.py
#coding=utf-8
import sys
import os
import re
import json
import ldap
import types
import json
import requests
import urllib
import argparse
import datetime
import xlrd
import xlwt
import cookielib 
import urllib2
from requests.packages.urllib3.exceptions import InsecureRequestWarning



requests.packages.urllib3.disable_warnings(InsecureRequestWarning)
requests_Session=requests.Session()
url = "https://login.microsoftonline.com/"

url = "https://login.microsoftonline.com/common/oauth2/authorize"
redirect_uri = "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce"


post_data = {
"grant_type":"authorization_code",
"client_id": "871c010f-5e61-4fb1-83ac-98610a7e9110",
"response_mode": "form_post",
"response_type": "code id_token",
"scope": "openid profile",
# "state": "OpenIdConnect.AuthenticationProperties=NlVJC5Uf-Kkk3Q9ANvOuJFT9NCz4QIGWGQHM5Kd-kMqMFDeFZaRMwZ9Wg0xtNTd6QqKNIYQRODzNUO_no2nlaa1Hzb4QkhMvBIs069c8DxxGSNqruXPB0-1hrimbIW6GiVp8OXRGBCKyoAgcDYMcnQ",
# "nonce": "636836448862924145.YmQ1MWYyNDMtYjg5Mi00NDJkLWEzYWMtMTkxNTU4NjE1NzRhMzE1YjlhZjYtMGM0NS00YmMzLWI5ZDUtYjExNDIwZDlkMDdj",
"site_id": "500453",
# "redirect_uri": "https://app.powerbi.com/home",
"redirect_uri": redirect_uri,
"post_logout_redirect_uri": "https://app.powerbi.com/home",
"resource": "https://analysis.windows.net/powerbi/api",
"nux": 1,
"msafed": 0,
}
headers = {
"Accept": "text/json",
"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8;application/x-www-form-urlencoded",
"Accept-Encoding": "gzip, deflate, br",
"Accept-Language": "en-US,en;q=0.9",
"Cache-Control": "max-age=0",
"Connection": "keep-alive",
"Host": "login.microsoftonline.com",
"Referer": "https://login.microsoftonline.com/login.srf?client-request-id=4cd6dba6-6fc5-4cac-81f2-36b5323d843b",
"Upgrade-Insecure-Requests": "1",
"Cookie": "CkTst=G1548039870935; MSCC=1545122863; ESTSSSOTILES=1; AADSSOTILES=1; ESTSSC=00; esctx=AQABAAAAAACEfexXxjamQb3OeGQ4Gugvy3qzG-ZDw_c-u3lAT-R7ayiZHxQYISw1povWJlWQerGPYEJsIceWhmGWyBgu39Psn2dcf-TkUP8aJK0lJ-oG-krdEAxaGjnA1YW1W-A2GNWOmSZZBN7_5c-wfxCy0LXT73MYV-8pw7_dEpYQJPT3sXTNQ7Z9Uy-mZGSPAGiA-YAgAA; stsservicecookie=ests; ESTSLOGOUTREDIRECT=MDtodHRwczovL2FwcC5wb3dlcmJpLmNvbS9TaWdub3V0O1RydWU=; ESTSAUTHLIGHT=+73031525-2d7a-42ba-a7b6-d6207caf1a8f; ESTSAUTHPERSISTENT=AQABAAQAAACEfexXxjamQb3OeGQ4GugvQxP9uhSYLjZz7Gsy57MsuXHADfQJtnQHQPSrlvKSCxw3LxgjcqB5enu7mUSlnoYMxbg9jyTbX1hXMoBTEknEIwmn5Ct7NKfhVnwMkIjCyo_gT8JKawOHr7jeQ3Ri_0SthvZylV9hqk82jZQxYqnmogjrFhvRKhLv-tisrAPdE9pdfIZCn73a1zzgDe2M2prbIGUDIicVjUDeAq9mJU3JHZvzQtB8eYxXtwc3nUv8ImBZReubDciEaJjfrF795BKZxN6YHm-Az-GLYGOTiyhZwUXfK0C3CksqkRIPCgsMyBpP0zW2ZXm_JmZNXWQOlIs9tg0qyiTUJ08aQUe5VlKlvcpn46hJfd9PY2hO5hu14HSnNW32rrtQNkmCPqd83zkfibwTcoNNoguoE2NPsyWAA_pgRVmStAXQ6KXgdfIvv15UqsMBST5WZNBD2_AflC2loY8k0yMtXc8OBhcN8U0zDr-S62TN4hQVfy9dHhhNp22RGJ2R2d2MANaIGFiwnpOTzC8IBpjcrWlm1zHJ5aO3SPMU7UmTSZGFkVMfJkwQIkkvGR2y6z5zcHibO8DvcrVqQUY7ISlp5IPntmQiCUFLX-P63s7Rwfr792GnIm1pdKAgACAAQABQAQAA; ESTSAUTH=AQABAAQAAACEfexXxjamQb3OeGQ4Gugv7tlELxVAbK_ikO34BrT_UyawUzDW6Xd9u7SnVKNAQAYZZzb6dbjGOGzcF-KjVdfXnPn83Nc9AhzLS_FJf016h8eikobjGrxtdpQAz5rqNgnnb2jqjFtb3d22b7lWvzm1mqm3lGImcnIBy9FvTmgy0xMBNWbWG4hYNL3oTWc-RjL_Iu_udfd7wU1t2GOFWxYKaNgpWu7rf0YvLnmQHLC9OySHZ55O53ptoc5dUgq_nnJkPV0r_esMh6UBJtBjjgEI10Y_9gWEM_904jZJjEbfEIXf-5sqPGrXECZGLDUBxBWdifE3h1irqWjpG18Zvkt7cDZJAIf_YzVb3YhpwLLgo91C8DmijqVZHkLLnGClaGFuDNxoF1UMhxiLqox6F9pef4N1IT7CuEgNakwEytt7aSCOj59Xq-1ZKpw0ChuwW39hAhr2SgKOlsxNZn60AZJDGmgZPdMfzfbqOPUTO_WnUUD9m-RInMw-LoklbxvvQKN1aaFGWpfOdNH36JqqmcsHM9eh36vnCUaJjOWM8HCSatxdmBhONZbS823pESOLNguQ3Xrc0b1XkzcOg0nl4UiLsirNbgi87sQQ5A81ppROBwHbEFKal8hTUaxHIciBF_cF73qNWeVPzw9RJtLmbxdh7sAy-9sE2rR-Zpa89jLLOso7N_XTLdqkZ5abQ2uHNFul0R6xpgGPT_7WdeBbU2XE7rhf7Wu660wHraE1I4m65p6bA-abNKh4DFMr2IAKbtGPvQNWH_znnRMr2eP0IQyjMf-vuHEC3d0hMiLr3eFPM5M2q77gH64MPeTI2_eFzx2LwdJSRTnzTkx1YqcYO1Rdr6jSwNWvKEcG7zMq1XDwVyAAIABAAAACAAA; buid=AQABAAEAAACEfexXxjamQb3OeGQ4Gugv_e7HU2DC67f9ZT1w6JtNIX6RU4y7-AD0iS8Q-EMSNNF--mWsGgpRIAXhU5JTmiXPK_VVdFzsOJNYu1yG6L2qVHYa73j3-hwhFHaI6AhmtJE_YGVDxn8rRFUnggpnprTwz2nXoy9pjlrvlxYye3I_Ii1VAYP3SHsZf8Ufb2bFv7sgAA; CCState=Q2xFS1FXeHBiaTR5TG14cFFHNXZhMmxoTFhOaVpXeHNMbU52Ylh4aGNIQTZNREF3TURBd01ETXRNREF3TUMwd1ptWXhMV05sTURBdE1EQXdNREF3TURBd01EQXdFZ0VBR2drSjNzTHo0aktBMWtnS1VRcEJiR2x1TGpJdWJHbEFibTlyYVdFdGMySmxiR3d1WTI5dGZHRndjRG80TnpGak1ERXdaaTAxWlRZeExUUm1ZakV0T0ROaFl5MDVPRFl4TUdFM1pUa3hNVEFTQVFBYUNRbDN6Q0NYWDMvV1NCSVNDaENlSnNWNWJjU2hTNWdpRThsTU5CY1dHZ2tKZHlyeFNXQi8xa2c9; SignInStateCookie=CAQABAAIAAACEfexXxjamQb3OeGQ4Gugvap6ODt0kskDVUvdZ7XBm561DsYm5nMwTzld_6QxAI4mT_H5VmR8zPRLRkx4lMXEfYcPAXSbVYDMG6UIHR7wx-s4QxNhFQB5CVau5KTo-nAbaftqx2AS59t22bEca_WhZTO5ZAlrAWecnwDWYmMz6XGVbhxKuiVeAJbKPkXYKP1Z_qb6WAn_0CrsXKG6o8s2wVbejfz1HE0L8lMDyLfDj8gx3TFxUtXKxCMUzf1UjSQcSr8G0zkW_ueoJesMLRrHJEQL8MLMzJJu5G46xK0BDK9UsvodDbB4pGvEsI5m442-hoouJGUy2c8O3IVUZbJ_fL74adAHSrs10Hm0NK9f-H-F-SKMqHKvRsPv8DUIdb6V8jJL0-tw8Mzqx3Lx99pIodbKxfJ6tQpHFGTT2VOvOGiAA; fpc=AXrEb206QC1HgjZAfDM7p1F5nfwWAQC_8tZJYH_WCA; x-ms-gateway-slice=012",
"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36"
}
response = requests.post(url, data=post_data, headers=headers)
print "======" ,response.headers
print "=====", type(response.text),response.text









