import os
from PIL import Image, ImageDraw, ImageFilter

def obfuscate_image_simple(image_path):
    # 1. Create a dummy image if it doesn't exist so you can test it instantly
    if not os.path.exists(image_path):
        print(f"Creating a dummy '{image_path}' for simulation...")
        # Create a clean canvas
        img = Image.new('RGB', (500, 250), color=(30, 41, 59))
        d = ImageDraw.Draw(img)
        # Draw mock text on the canvas
        d.text((50, 60), "User Profile: John Doe", fill=(200, 200, 200))
        d.text((50, 110), "CONFIDENTIAL PASSWORD: SuperSecret123", fill=(239, 68, 68))
        img.save(image_path)

    # 2. Open the image
    original_img = Image.open(image_path)
    
    # 3. Define the bounding box area of the sensitive text you want to blur
    # Format: (left, top, right, bottom)
    sensitive_box = (45, 100, 430, 140) 
    
    # 4. Crop, apply a heavy Gaussian blur, and paste it back
    cropped_region = original_img.crop(sensitive_box)
    blurred_region = cropped_region.filter(ImageFilter.GaussianBlur(radius=15))
    original_img.paste(blurred_region, sensitive_box)
    
    # 5. Convert to RGB if the image has an alpha channel (RGBA) to prevent JPEG saving errors
    if original_img.mode in ('RGBA', 'LA') or (original_img.mode == 'P' and 'transparency' in original_img.info):
        original_img = original_img.convert('RGB')
    
    # 6. Save the final obfuscated image
    output_path = 'obfuscated_image.jpg'
    original_img.save(output_path, 'JPEG')
    return output_path

# Set the path to the image file
image_path = 'original_image.jpg'

# Obfuscate the image
obfuscated_image_path = obfuscate_image_simple(image_path)
print('Obfuscated image path:', obfuscated_image_path)