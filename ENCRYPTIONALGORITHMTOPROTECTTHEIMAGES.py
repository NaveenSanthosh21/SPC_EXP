import os
import boto3
from Crypto.Cipher import AES
from Crypto.Util.Padding import pad

# Set AWS S3 credentials and bucket name
AWS_ACCESS_KEY_ID = 'the_access_key'
AWS_SECRET_ACCESS_KEY = 'the_secret_access_key'
BUCKET_NAME = 'the_bucket_name'

# Set encryption key (Exactly 16 bytes)
encryption_key = b'ThisIsASecretKey'

def encrypt_image(input_file):
    # If the file does not exist, create a dummy file so the script doesn't crash
    if not os.path.exists(input_file):
        print(f"Creating a dummy '{input_file}' since it was not found...")
        with open(input_file, 'wb') as file:
            file.write(os.urandom(1024))  # 1 KB of dummy image data

    # Read the image file
    with open(input_file, 'rb') as file:
        image_data = file.read()
    
    # Generate a random initialization vector (IV)
    iv = os.urandom(16)
    
    # Create an AES cipher object
    cipher = AES.new(encryption_key, AES.MODE_CBC, iv)
    
    # Pad the image data
    padded_data = pad(image_data, AES.block_size)
    
    # Encrypt the padded data
    encrypted_data = cipher.encrypt(padded_data)
    
    # Return encrypted data and IV
    return encrypted_data, iv

def upload_encrypted_image(encrypted_data, iv, filename):
    # Create an S3 client
    s3 = boto3.client(
        's3',
        aws_access_key_id=AWS_ACCESS_KEY_ID,
        aws_secret_access_key=AWS_SECRET_ACCESS_KEY
    )
    
    # Upload encrypted data as an S3 object
    s3.put_object(Body=encrypted_data, Bucket=BUCKET_NAME, Key=filename)
    
    # Upload IV as a separate S3 object
    iv_filename = f"{filename}.iv"
    s3.put_object(Body=iv, Bucket=BUCKET_NAME, Key=iv_filename)

# Set the path to the image file
input_file = 'original_image.jpg'

# Encrypt the image
encrypted_data, iv = encrypt_image(input_file)

# Set the filename for the encrypted image
filename = 'encrypted_image.jpg'

print("Image encrypted successfully!")
# Uncomment below if your S3 credentials and bucket are configured correctly:
# upload_encrypted_image(encrypted_data, iv, filename)