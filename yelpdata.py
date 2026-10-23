import json
import pandas as pd
import requests
from requests.exceptions import Timeout
import subprocess
import sys


def getYelpData():

    with open("./CST8319_DB/yelp_academic_dataset_business.json", 'r', encoding='utf-8') as file:

        for i, line in enumerate(file):
            if i >= 5: 
                break

        data = json.loads(line)
    

    buisness_Id = data.get("buisness_id",[])
    buisness_name = []
    address = [] 
    city = []
    state = []
    postal_code = []
    stars = [] 
    review_count = []
    attributes = [] 
    cateogories = []

    print(data)

getYelpData()


    