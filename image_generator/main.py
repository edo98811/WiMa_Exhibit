#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import numpy as np
import nibabel as nib
import matplotlib.pyplot as plt
from scipy.ndimage import binary_dilation, binary_erosion
import os

files = ['s1404', 's1350', 's0726']
organs = ['heart', 'stomach', 'liver', 'kidney_left', 'lung_upper_lobe_left']
false_organs = ['lung_upper_lobe_left', 'liver', 'spleen', 'spleen', 'heart']
coronal_slice_index = [120, 100, 130, 125, 117]

def save_coronal_slices(img_data, seg_data, output_dir):
    y_dim = img_data.shape[1]
    for y in range(y_dim):
        seg_slice = seg_data[:, y, :]
        img_slice = img_data[:, y, :]
        if np.any(seg_slice):  # Only plot if the mask is not all zeros
            fig, axes = plt.subplots(1, 2, figsize=(10, 5))

            # CT image
            axes[0].imshow(img_slice.T, cmap='gray', origin='lower')
            axes[0].set_title(f'CT Coronal y={y}')
            axes[0].axis('off')

            # CT image with segmentation outline
            axes[1].imshow(img_slice.T, cmap='gray', origin='lower')
            axes[1].contour(seg_slice.T, colors='red', linewidths=1)
            axes[1].set_title('Outline')
            axes[1].axis('off')

            plt.tight_layout()
            fig.savefig(f'{output_dir}/coronal_y_{y}.png', bbox_inches='tight')
            plt.close(fig)

def save_mid_image(img_data, seg_data, output_dir, organ, slice_index):

    if slice_index >= img_data.shape[1]:
        print(f"Warning: y={slice_index} is out of bounds for {organ} in the current image. Using last slice instead.")
        slice_index = img_data.shape[1] - 1

    img_slice = img_data[:, slice_index, :].T
    seg_slice = seg_data[:, slice_index, :].T

    fig, axes = plt.subplots(1, 6, figsize=(22, 4))
    img_slice_flipped = np.fliplr(img_slice)
    seg_slice_flipped = np.fliplr(seg_slice)

    # Column 1: CT image
    axes[0].imshow(img_slice_flipped, cmap='gray', origin='lower')
    axes[0].set_title(f'Coronal (y={slice_index})')
    axes[0].set_ylabel(f'{organ} Coronal (y={slice_index})')
    axes[0].axis('off')

    # Column 2: Segmentation outline
    axes[1].imshow(img_slice_flipped, cmap='gray', origin='lower')
    axes[1].contour(seg_slice_flipped, levels=[0.5], colors='yellow', linewidths=1)
    axes[1].set_title('Outline')
    axes[1].axis('off')

    # Column 3: Overlay
    axes[2].imshow(img_slice_flipped, cmap='gray', origin='lower')
    alpha_mask = np.zeros_like(seg_slice_flipped, dtype=float)
    alpha_mask[seg_slice_flipped > 0] = 0.5
    axes[2].imshow(seg_slice_flipped, cmap='summer', alpha=alpha_mask, origin='lower')
    axes[2].set_title('Overlay')
    axes[2].axis('off')

    # Column 4: Only the outer boundary of the 10-pixel dilated region
    axes[3].imshow(img_slice_flipped, cmap='gray', origin='lower')
    dilated_mask = binary_dilation(seg_slice_flipped > 0, iterations=10)
    axes[3].contour(dilated_mask, levels=[0.5], colors='red', linewidths=1)
    axes[3].set_title('Oversized')
    axes[3].axis('off')

    # Column 5: Only the inner boundary of the 10-pixel eroded region
    axes[4].imshow(img_slice_flipped, cmap='gray', origin='lower')
    eroded_mask = binary_erosion(seg_slice_flipped > 0, iterations=10)
    axes[4].contour(eroded_mask, levels=[0.5], colors='blue', linewidths=1)
    axes[4].set_title('Undersized')
    axes[4].axis('off')

    plt.tight_layout()
    fig.savefig(f'{output_dir}/summary_coronal_y_{slice_index}.png', bbox_inches='tight')
    plt.close(fig)

for file in files:
    # Load the organ (CT) image
    organ_path = f"Totalsegmentator/{file}/ct.nii.gz"
    if not os.path.exists(organ_path):
        print(f"CT image for {file} not found, skipping.")
        continue

    img = nib.load(organ_path)
    img_data = img.get_fdata()

    for idx, organ in enumerate(organs):
        slice_index = coronal_slice_index[idx]
        segmentation_path = f"Totalsegmentator/{file}/segmentations/{organ}.nii.gz"
        if not os.path.exists(segmentation_path):
            print(f"Segmentation for {organ} in {file} not found, skipping.")
            continue

        seg = nib.load(segmentation_path)
        seg_data = seg.get_fdata()

        output_dir = f'png_images/{file}/{organ}'
        os.makedirs(output_dir, exist_ok=True)

        # Save all coronal slices
        save_coronal_slices(img_data, seg_data, output_dir)

        # Save the summary figure for the specified coronal slice
        save_mid_image(img_data, seg_data, output_dir, organ, slice_index)
