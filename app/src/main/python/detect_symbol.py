# import cv2
# import numpy as np

def detect_symbol(image_bytes):
    # # Convert bytes to OpenCV image
    # np_arr = np.frombuffer(image_bytes, np.uint8)
    # img = cv2.imdecode(np_arr, cv2.IMREAD_GRAYSCALE)
    #
    # # --- SIMPLE DEMO LOGIC ---
    # # Replace with your real detection
    # h, w = img.shape

    if 25 > 30:
        label = "horizontal_shape"
    else:
        label = "vertical_shape"

    confidence = 0.85

    return {
        "label": label,
        "confidence": confidence
    }
