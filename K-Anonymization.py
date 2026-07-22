import pandas as pd

# Original dataset
data = pd.DataFrame({
    'Name': ['John Doe', 'Jane Smith', 'Michael Johnson'],
    'Zip Code': ['12345', '67890', '54321'],
    'Age': [25, 30, 35]
})

# K-anonymization with generalization
data['Name'] = 'Anonymous'
data['Zip Code'] = 'XXXXX'

# Output anonymized dataset
print(data)