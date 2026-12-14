
import csv
from pathlib import Path
from decimal import Decimal
import oracledb

# Read the private database configuration
root = Path(__file__).resolve().parent
config_file = root / "CanadaEats/CanadaEats/src/main/resources/db.properties"

settings = {}

for line in config_file.read_text().splitlines():
    line = line.strip()
    if line and not line.startswith("#") and "=" in line:
        key, value = line.split("=", 1)
        settings[key.strip()] = value.strip()

dsn = settings["db.url"].removeprefix("jdbc:oracle:thin:@")

# Convert missing values to NULL
def clean(value, max_bytes=None):
    value = (value or "").strip()

    if value in ("", ".."):
        return None

    if max_bytes and len(value.encode("utf-8")) > max_bytes:
        raise ValueError(f"Value exceeds {max_bytes} bytes: {value[:50]}")

    return value

def number(value):
    value = clean(value)
    return Decimal(value) if value is not None else None

# Match the real Oracle BUSINESSES columns
fields = [
    ("Business_Name", 200),
    ("Address", 300),
    ("City", 100),
    ("State", 100),
    ("Postal_Code", 20),
    ("Business_Sector", 300),
    ("Business_Subsector", 200),
    ("NAICS", 20),
    ("NAICS_Description", 300),
    ("Employees", 50),
    ("Status", 50)
]

records = []
used_ids = set()
generated_ids = 0

with (root / "canada_eats_dataset2.csv").open(
        newline="", encoding="utf-8-sig") as file:

    reader = csv.DictReader(file)

    for row_number, row in enumerate(reader, start=2):
        business_id = clean(row["Business_ID"], 100)

        # Generate IDs for missing or repeated IDs
        if business_id is None or business_id in used_ids:
            business_id = f"CSVROW-{row_number:08d}"
            generated_ids += 1

        if business_id in used_ids:
            raise ValueError(f"Duplicate generated ID: {business_id}")

        used_ids.add(business_id)

        values = [business_id]

        for field, limit in fields:
            values.append(clean(row[field],limit))

        values.append(number(row["Latitude"]))
        values.append(number(row["Longitude"]))

        records.append(tuple(values))

sql = """
INSERT INTO BUSINESSES (
    BUSINESS_ID, BUSINESS_NAME, ADDRESS, CITY, STATE,
    POSTAL_CODE, BUSINESS_SECTOR, BUSINESS_SUBSECTOR,
    NAICS, NAICS_DESCRIPTION, EMPLOYEES, STATUS,
    LATITUDE, LONGITUDE
) VALUES (
    :1, :2, :3, :4, :5, :6, :7,
    :8, :9, :10, :11, :12, :13, :14
)
"""

connection = oracledb.connect(
    user=settings["db.user"],
    password=settings["db.password"],
    dsn=dsn
)

try:
    cursor = connection.cursor()

    # Verify the schema before inserting records
    cursor.execute("SELECT table_name FROM user_tables")
    tables = {row[0] for row in cursor}

    required = {
        "USERS", "ROLES", "BUSINESSES",
        "CATEGORIES", "BUSINESS_CATEGORIES",
        "REVIEWS", "FAVOURITES"
    }

    missing = required - tables
    if missing:
        raise RuntimeError(f"Missing Oracle tables: {sorted(missing)}")

    # Prevent accidentally importing the dataset twice
    cursor.execute("SELECT COUNT(*) FROM BUSINESSES")
    if cursor.fetchone()[0] != 0:
        raise RuntimeError("BUSINESSES already contains records. Import stopped.")

    for start in range(0, len(records), 500):
        cursor.executemany(sql, records[start:start + 500])

    connection.commit()

    print("Import successful!")
    print("Businesses imported:", len(records))
    print("Unique IDs generated:", generated_ids)

except Exception:
    connection.rollback()
    raise

finally:
    connection.close()
