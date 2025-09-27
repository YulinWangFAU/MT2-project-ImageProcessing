# MT2 Project - Image Processing

This repository contains the source code for the **Medical Engineering II** course project.  
The project implements several classic image processing tasks as ImageJ plugins.

---

## 📂 Project Structure

MT2-project-ImageProcessing/
│── plugins/ # Main Java plugins (core code)
│ ├── Task_1_Threshold
│ ├── Task_2_EvaluateSegmentation
│ ├── Task_3_Otsu
│ ├── Task_4_EdgeDetection
│ ├── Task_4_Filters
│ ├── Task_5_CannyEdgeDetection
│ └── User_Interface
│
│── img/ # Example images and results
│── .gitignore # Git ignore rules
│── README.md # Project description
│── MT2-project-ImageProcessing.iml
│── ij.jar # External ImageJ library (not included in git)


---

## 🚀 Features
- **Task 1: Thresholding**  
  Apply a global threshold with optional illumination correction.

- **Task 2: Segmentation Evaluation**  
  Compare segmentation results with ground truth.

- **Task 3: Otsu Thresholding**  
  Automatic global thresholding using Otsu’s method.

- **Task 4: Edge Detection**  
  Sobel, Prewitt, Scharr filters.

- **Task 5: Canny Edge Detection**  
  Multi-step algorithm (Gaussian blur, gradient, non-max suppression, hysteresis).

- **Filters**  
  Various image filters for preprocessing.

- **User Interface**  
  Simple UI for selecting and running plugins.

---

## 🛠️ Requirements
- Java 8+
- [ImageJ](https://imagej.net/software/imagej/)
- `ij.jar` must be included in the project classpath.

---

## ▶️ How to Run
1. Clone this repository:
   ```bash
   git clone https://github.com/your-username/MT2-project-ImageProcessing.git

2. Open the project in IntelliJ IDEA (or another Java IDE).
3. Add ij.jar to your project libraries.
4. Build and run the desired plugin class (e.g., Task_1_Threshold).