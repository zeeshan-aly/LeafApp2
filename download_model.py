import tensorflow as tf
import tensorflow_hub as hub
import numpy as np
import os

def download_and_convert_model():
    # Create assets directory if it doesn't exist
    os.makedirs('app/src/main/assets', exist_ok=True)
    
    # Download MobileNetV2 model from TensorFlow Hub
    model = tf.keras.Sequential([
        hub.KerasLayer("https://tfhub.dev/google/tf2-preview/mobilenet_v2/feature_vector/4", 
                      trainable=False),
        tf.keras.layers.Dense(10, activation='softmax')  # 10 classes for leaf types
    ])
    
    # Compile the model
    model.compile(
        optimizer='adam',
        loss='categorical_crossentropy',
        metrics=['accuracy']
    )
    
    # Convert to TFLite
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    converter.target_spec.supported_types = [tf.float16]
    tflite_model = converter.convert()
    
    # Save the model
    with open('app/src/main/assets/leaf_model.tflite', 'wb') as f:
        f.write(tflite_model)
    
    print("Model downloaded and converted successfully!")

if __name__ == "__main__":
    download_and_convert_model() 