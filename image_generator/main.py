#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Created on Fri Jun 20 14:07:08 2025

@author: dativa
"""

#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Created on Fri Jun 20 14:07:08 2025

@author: dativa
"""
import numpy as np
import nibabel as nib
import matplotlib.pyplot as plt
from scipy.ndimage import binary_dilation, binary_erosion, label
import random

# Load the organ (CT) image
organ_path = 'Totalsegmentator/s0011/ct.nii.gz'
img = nib.load(organ_path)
img_data = img.get_fdata()

# Load the segmentation mask
segmentation_path = 'Totalsegmentator/s0011/segmentations/liver.nii.gz'
seg = nib.load(segmentation_path)
seg_data = seg.get_fdata()

# Get the shape of the data
x_dim, y_dim, z_dim = img_data.shape

# Get the middle indices
x = x_dim // 2  # sagittal
y = y_dim // 2  # coronal
z = z_dim // 2  # axial

# Create 3 rows (sagittal, coronal, axial) and 6 columns
fig, axes = plt.subplots(3, 6, figsize=(18, 7))

planes = [
    (img_data[x, :, :].T, seg_data[x, :, :].T, f'Sagittal (x={x})'),
    (img_data[:, y, :].T, seg_data[:, y, :].T, f'Coronal (y={y})'),
    (img_data[:, :, z].T, seg_data[:, :, z].T, f'Axial (z={z})')
]

for row, (img_slice, seg_slice, label_name) in enumerate(planes):
    # Column 1: CT image
    axes[row, 0].imshow(img_slice, cmap='gray', origin='lower')
    axes[row, 0].set_title('CT')
    axes[row, 0].set_ylabel(label_name)
    axes[row, 0].axis('off')

    # Column 2: Segmentation outline
    axes[row, 1].imshow(img_slice, cmap='gray', origin='lower')
    axes[row, 1].contour(seg_slice, levels=[0.5], colors='yellow', linewidths=1)
    axes[row, 1].set_title('Segmentation Outline')
    axes[row, 1].axis('off')

    # Column 3: Overlay
    axes[row, 2].imshow(img_slice, cmap='gray', origin='lower')
    alpha_mask = np.zeros_like(seg_slice, dtype=float)
    alpha_mask[seg_slice > 0] = 0.5
    axes[row, 2].imshow(seg_slice, cmap='summer', alpha=alpha_mask, origin='lower')
    axes[row, 2].set_title('Overlay')
    axes[row, 2].axis('off')

    # Column 4: Only the outer boundary of the 10-pixel dilated region
    axes[row, 3].imshow(img_slice, cmap='gray', origin='lower')
    dilated_mask = binary_dilation(seg_slice > 0, iterations=10)
    axes[row, 3].contour(dilated_mask, levels=[0.5], colors='red', linewidths=1)
    axes[row, 3].set_title('Outer 10px Boundary')
    axes[row, 3].axis('off')

    # Column 5: Only the inner boundary of the 10-pixel eroded region
    axes[row, 4].imshow(img_slice, cmap='gray', origin='lower')
    eroded_mask = binary_erosion(seg_slice > 0, iterations=10)
    axes[row, 4].contour(eroded_mask, levels=[0.5], colors='blue', linewidths=1)
    axes[row, 4].set_title('Inner -10px Boundary')
    axes[row, 4].axis('off')

    # Column 6: Dilation on left, erosion on right, fill gap to make one mask
    axes[row, 5].imshow(img_slice, cmap='gray', origin='lower')
    mid_x = seg_slice.shape[0] // 2

    # Split mask
    left_mask = np.zeros_like(seg_slice, dtype=bool)
    right_mask = np.zeros_like(seg_slice, dtype=bool)
    left_mask[:mid_x, :] = seg_slice[:mid_x, :] > 0
    right_mask[mid_x:, :] = seg_slice[mid_x:, :] > 0

    # Random iterations for demonstration
    dil_iter = random.randint(5, 15)
    ero_iter = random.randint(5, 15)

    # Apply dilation and erosion
    left_morphed = binary_dilation(left_mask, iterations=dil_iter)
    right_morphed = binary_erosion(right_mask, iterations=ero_iter)

    # Merge both halves
    combined_mask = left_morphed | right_morphed

    # Label connected components
    labeled_mask, num_features = label(combined_mask)  # [1][2][4]

    # Find the largest connected component (excluding background label 0)
    if num_features > 0:
        sizes = np.bincount(labeled_mask.ravel())
        sizes[0] = 0  # background
        largest_label = sizes.argmax()
        final_mask = labeled_mask == largest_label
    else:
        final_mask = np.zeros_like(combined_mask)

    # Show the boundary of the final merged mask as a single contour
    axes[row, 5].contour(final_mask, levels=[0.5], colors='green', linewidths=1)
    axes[row, 5].set_title(f'Dilate left ({dil_iter}), Erode right ({ero_iter})')
    axes[row, 5].axis('off')

plt.tight_layout()
plt.show()
