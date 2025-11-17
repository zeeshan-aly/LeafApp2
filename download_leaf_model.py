import os
import requests

def download_model():
    # Create assets directory if it doesn't exist
    os.makedirs('app/src/main/assets', exist_ok=True)
    
    # URL of the pre-trained model
    model_url = "https://storage.googleapis.com/tfhub-lite-models/google/lite-model/mobilenet_v2_100_224/1/default/1.tflite"
    
    print("Downloading model...")
    try:
        response = requests.get(model_url)
        response.raise_for_status()  # Raise an exception for bad status codes
        
        # Save the model
        model_path = 'app/src/main/assets/leaf_model.tflite'
        with open(model_path, 'wb') as f:
            f.write(response.content)
        print(f"Model downloaded successfully to {model_path}")
    except requests.exceptions.RequestException as e:
        print(f"Error downloading model: {e}")
        return False
    
    return True

if __name__ == "__main__":
    download_model() 