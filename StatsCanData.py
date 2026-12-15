# Ariana Hrlic
# Stats Canada Data set used for Canada Eats

import json
import pandas as pd
import requests
from requests.exceptions import Timeout
import subprocess
import sys


def getStatsCanData():

    canadian_State_Codes = [
        "AB", "BC", "MB", "NB", "NL", "NS", "NT",
        "NU", "ON", "PE", "QC", "SK", "YT",
    ]

    with open("./CST8319_DB/ODBus_v1.csv", "r", encoding="latin1") as file:
        df = pd.read_csv(file, dtype=str, low_memory=False)

    print("Total businesses:", len(df))

    # Restaurant and food-service keywords
    keywords = [
        "restaurant",
        "fast food",
        "cafe",
        "coffee shop",
        "pizza",
        "takeout",
        "diner",
        "cafeteria",
        "food truck",
        "catering",
        "snack bar",
        "ice cream",
        "drinking place",
        "pub",
        "bar",
        "food service",
        "food services",
        "eating place",
    ]

   
    description_columns = [
        "NAICS_descr",
        "business_sector",
        "business_subsector"
    ]

    descriptions = (
        df[description_columns]
        .fillna("")
        .agg(" ".join, axis=1)
    )

   
    food_mask = descriptions.str.contains(
        "|".join(keywords),
        case=False,
        na=False,
        regex=True
    )

    food_df = df[food_mask].copy()

    
    excluded_keywords = [
        "car rental",
        "vehicle rental",
        "automobile rental",
        "truck rental",
        "grocery",
        "supermarket",
        "convenience store",
        "food retail",
        "retail store",
        "retail trade",
        "clothing store",
        "department store",
        "hardware store",
        "furniture store",
        "electronics store",
        "gas station",
        "liquor store",
        "motor vehicle dealer",
        "automotive",
        "car dealership",
        "repair shop",
        "beauty salon",
        "barber shop",
        "shoe store",
        "book store",
        "pharmacy",
        "shopping centre",
    ]

    exclude_mask = (
        food_df["NAICS_descr"]
        .fillna("")
        .str.contains(
            "|".join(excluded_keywords),
            case=False,
            na=False,
            regex=True
        )
        |
        food_df["business_sector"]
        .fillna("")
        .str.contains(
            "|".join(excluded_keywords),
            case=False,
            na=False,
            regex=True
        )
        |
        food_df["business_subsector"]
        .fillna("")
        .str.contains(
            "|".join(excluded_keywords),
            case=False,
            na=False,
            regex=True
        )
    )

    food_df = food_df[~exclude_mask]

   
    food_df = food_df[
        food_df["prov_terr"].isin(canadian_State_Codes)
    ]

   
    businesses_df = food_df[
        [
            "business_id_no",
            "business_name",
            "full_address",
            "city",
            "prov_terr",
            "postal_code",
            "business_sector",
            "business_subsector",
            "derived_NAICS",
            "NAICS_descr",
            "total_no_employees",
            "status",
            "latitude",
            "longitude",
        ]
    ].copy()

  
    businesses_df.columns = [
        "Business_ID",
        "Business_Name",
        "Address",
        "City",
        "State",
        "Postal_Code",
        "Business_Sector",
        "Business_Subsector",
        "NAICS",
        "NAICS_Description",
        "Employees",
        "Status",
        "Latitude",
        "Longitude",
    ]

    print("\nTotal Canadian restaurants:", len(businesses_df))

    print("\nBusiness DataFrame:")
    print(businesses_df.head(20).to_string(index=False))

    # Export CSV
    businesses_df.to_csv("canada_eats_dataset2.csv", index=False)

    print("\nSaved to canada_eats_dataset.csv")

    return businesses_df


df = getStatsCanData()
