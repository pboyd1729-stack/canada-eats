#Ariana Hrlic
#yelp data to mysql database WIP 
import json
import pandas as pd
import requests
from requests.exceptions import Timeout
import subprocess
import sys


def getYelpData():

    canadian_State_Codes = ["AB", "BC", "MB", "NB", "NL", "NS", "NT",
    "NU", "ON", "PE", "QC", "SK", "YT"]

    buisnesses = []
    business_ids= []
    business_name = []
    address = [] 
    city = []
    state = []
    postal_code = []
    stars = [] 
    review_count = []
    is_open = []
    attributes = [] 
    cateogories = []
    

    with open("./CST8319_DB/yelp_academic_dataset_business.json", 'r', encoding='utf-8') as file:

        for i, line in enumerate(file):
            buisness = json.loads(line)
            buisnesses.append(buisness)

            business_ids.append(buisness["business_id"])
            business_name.append(buisness["name"])
            address.append(buisness["address"])
            city.append(buisness["city"])
            state.append(buisness["state"])
            postal_code.append(buisness["postal_code"])
            stars.append(buisness["stars"])
            review_count.append(buisness["review_count"])
            is_open.append(buisness["is_open"])
            attributes.append(buisness["attributes"])
            #cateogories.append(buisness["cateogories"])
            
            
    
    for i in range(len(business_ids)): 
        current_state = state[i] 

        for j in range(len(canadian_State_Codes)):
            if current_state == canadian_State_Codes[j]:
                print(business_ids[i], business_name[i],address[i],city[i],state[i],postal_code[i],stars[i],review_count[i])
    

    

    
    #print(buisnesses[0]["name"])
    #print(state)
getYelpData()



    