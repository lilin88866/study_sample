# python_webdriver.py
from selenium import webdriver
import re,time
# driver= webdriver.Chrome(executable_path=r"C:\Program Files (x86)\Python27\geckodriver.exe")
driver=browser = webdriver.Chrome()



# driver = webdriver.Firefox()

# url = "https://l11li:Nokia1901@login.microsoftonline.com/common/oauth2/authorize?client_id=871c010f-5e61-4fb1-83ac-98610a7e9110&response_mode=form_post&response_type=code+id_token&scope=openid+profile&state=OpenIdConnect.AuthenticationProperties%3dCofBpSxDv7Mv5yacaJifKgRP3mfqv2SC4UZUA0OFQqqdvU6rRkgF44yurbsMijfmPkbr5pL-qYwYePJQEfhQM5xZikM5uw0OMdlJCXO59z88VzNsURBFAjvJKodNwjnCiRxcXjY9VNWaYkVn2pvU3cW58WR1BipvNqUHhHCYKyYCrlH-SDsBtSqItsiMaZOfnktx1YAhrous0lV1Hr8i6OnsCENJd_4fO1wfJpGoupPmzF56Z5oAOVS0bk31iMm9x2jhJ8BQ9w1o6h9NKMY0glFVLF8QR01q8-OFnjUfRhv_9IOo2hFzDZkR29vBeN4ycdXUnaBJdP1eQwmeNYjvlg&nonce=636838224595718112.YmU0MTY0ZGQtYjhiZC00ZWJjLWIxMTYtYTE2YWUyMWM4MDRiOGQ5NGVjMDYtMTQ4My00MjY5LTgxODktZWEyNDNjOTcwNjEz&site_id=500453&redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSection0f1b0c08093e01305dbe&post_logout_redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSection0f1b0c08093e01305dbe&resource=https%3a%2f%2fanalysis.windows.net%2fpowerbi%2fapi&nux=1&msafed=0"
url = "https://l11li:Nokia1901@sts.glb.nokia.com/adfs/ls/wia?client-request-id=17f3c1f1-0e49-42c6-a081-16605de911b8&wa=wsignin1.0&wtrealm=urn%3afederation%3aMicrosoftOnline&wctx=LoginOptions%3D3%26estsredirect%3d2%26estsrequest%3drQIIAc2TvY_jVBTFx5PZsLtCy4IQTDkFBUJy_J5jO3bESuR7kont2ImTsSU02H7P8XMc27E9dpKOBlFuvRWinJJqoUCiodhqJbotqYCKj4YGiQQh_gaaW9x7inN0f-eDCqzB5ntiA7oAAo_msQBpznMgLdZtl5ZEAQK7gSUIwajKA8Dx9fSth49_--6Pd4ePvm9_8ek7n3z885vP76hnlJ_nSdZkGDtJaklc4tQhNTdeM8s0vk0yZo2Pl4zxPNv16g2JdiVHpDloc7QocYhGEsuLrocaHAuZFCdxmmcMRkDiJOTQEAGO5jiAaBGLDi0JCGGX5ZDjYkb_RzzFbk7iCHjQAS4QgVTHANYBjxz8nKJeUtTdaSbUBbEusizHS3wDihCyNXNtAHlmAmug5WbgE6sDgLUYBePFcHvY5-asx5oLYycvZE7u6kQdaLwymAdy18zlmcbJOwDkwOTHs-VW7a5ya9HbKV0lUGduqQS9_avTN9TWbe6zxxGnZI9_P33gxen6Jomz_Fnlr1M1wdEQdeIoOiSoHWU4yolrH9NM0jjBaU5w9qQTe-1kuu0WDbngd7Zrj4h3tdQn9bW3KdhphzMsowXUvrbZoMIQUn217HPc7jZ1MpkE3nqyclI-GdMbszTxZKT1PF-T-a1FVjJ_WwJVRuGoc63y0l4U53slM_R2vxUUo6sYKWUQdYi-da8DU5orC9tczSM2KYy6u-DFhQ7bJCmUjXHpX3bMq53ZScNLetrN2vl0M8wzItuW6kWrfAvNln-gIQPhHF6mIhHUKOv0lBG64TwVlt4oGRxYmaz3fV6w-LilzqfAWdUhkdfSlg38kdjWpBLGgi8pV7IJlmF_Pu6Lmg7gRqTVfhQYnu4XN9JQjVm_v-9aK52VijZWuJ2Lro3Ibo_QBGKtXGPFDIpweVd5_z9uIzvcZSSrlSRCcZnVIpwz_4J8QJd8VakecF7H0YvKo8NXIoIukjT2SIh_rJyHJKqxtZB8FMUrYtOZg8PwSP_LM-qXs9dBpXn_fvUxdX5ycfLnGfXlvUOFvv5w-sO3g3PlsyKf_-RXTl7cY66mQmBYs2BDiAd8x0BJbPCFDaNQ013tWulPvZaSj7djc_iEbcKnVepptfprlfr8tZNvHvyfC_jq4dssgBINIM1yF-DgXWqywPob0&cbcxt=&username=lin.2.li%40nokia-sbell.com&mkt=&lc="

driver.get(url)
time.sleep(3)
# print 'driver attributes:'
# print dir(driver)
# currentURL  = driver.getCurrentUrl()
sourceCode = driver.page_source
# print sourceCode

# id="input#i0116.form-control ltr_override"
# elem=driver.find_element_by_id('i0116').send_keys("lin.2.li@nokia-sbell.com")
# elem=driver.find_element_by_id('idSIButton9').click()
# time.sleep(60)

powerBIAccessToken= re.search(r"var powerBIAccessToken = '(.*)';",sourceCode).group(1)
print powerBIAccessToken
# "head","script"
driver.close()    

