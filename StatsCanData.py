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
        "AB",
        "BC",
        "MB",
        "NB",
        "NL",
        "NS",
        "NT",
        "NU",
        "ON",
        "PE",
        "QC",
        "SK",
        "YT",
    ]

    with open("./CST8319_DB/ODBus_v1.csv", "r", encoding="latin1") as file:

        df = pd.read_csv(file, dtype=str, low_memory=False)

    print("Total businesses:", len(df))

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
    ]

    food_df = df[
        df["NAICS_descr"].str.contains("|".join(keywords), case=False, na=False)
        | df["business_sector"].str.contains("|".join(keywords), case=False, na=False)
        | df["business_subsector"].str.contains(
            "|".join(keywords), case=False, na=False
        )
    ].copy()

    food_df = food_df[
        ~food_df["NAICS_descr"].str.contains(
            "grocery|supermarket|convenience store|food retail", case=False, na=False
        )
    ]

    food_df = food_df[food_df["prov_terr"].isin(canadian_State_Codes)]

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

    # Export one CSV file
    businesses_df.to_csv("canada_eats_dataset.csv", index=False)

    print("\nSaved to csv")

    return businesses_df


df = getStatsCanData()
