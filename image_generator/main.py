#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import numpy as np
import nibabel as nib
import matplotlib.pyplot as plt
from matplotlib.colors import ListedColormap
from scipy.ndimage import binary_dilation, binary_erosion
import os

files = ['s1404', 's1350', 's0726']
organs = ['heart', 'stomach', 'liver', 'kidney_left', 'lung_upper_lobe_left']
wrong_organs = [ 'lung_upper_lobe_left', 'kidney_left', 'spleen', 'spleen', 'heart']
coronal_slice_index = [120, 125, 130, 125, 124]  # Each index matches the organ in 'organs'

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

def plot_original(ax, img, title):
    ax.imshow(img, cmap='gray', origin='lower')
    ax.set_title(title)
    ax.axis('off')

def plot_image_with_contour(ax, img, mask, color, title):
    ax.imshow(img, cmap='gray', origin='lower')
    ax.contour(mask, levels=[0.5], colors=color, linewidths=1)
    ax.set_title(title)
    ax.axis('off')

def plot_image_with_overlay(ax, img, mask, cmap, title):
    ax.imshow(img, cmap='gray', origin='lower')
    alpha_mask = np.zeros_like(mask, dtype=float)
    alpha_mask[mask > 0] = 0.5
    ax.imshow(mask, cmap=cmap, alpha=alpha_mask, origin='lower')
    ax.set_title(title)
    ax.axis('off')

def ranked_mask_from_edge(mask):
    ranked = np.zeros_like(mask, dtype=int)
    current_mask = mask.astype(bool)
    value = 1
    while np.any(current_mask):
        edge_pixels = current_mask & (~binary_erosion(current_mask))
        ranked[edge_pixels] = value
        current_mask = binary_erosion(current_mask)
        value += 10
    return ranked

def plot_mask_heatmap_overlay(ax, img, mask, cmap='YlOrRd', title='Heatmap'):
    ranked = ranked_mask_from_edge(mask)
    ax.imshow(img, cmap='gray', origin='lower')
    alpha_mask = np.zeros_like(mask, dtype=float)
    alpha_mask[mask > 0] = 0.5
    im = ax.imshow(
        ranked,
        cmap=cmap,
        alpha=alpha_mask,
        origin='lower',
        interpolation='nearest'  # Ensures blocky, non-smooth heatmap
    )
    ax.set_title(title)
    ax.axis('off')

def save_mid_image(img_data, seg_data, wrong_seg_data, output_dir, organ, slice_index):
    if slice_index >= img_data.shape[1]:
        print(f"Warning: y={slice_index} is out of bounds for {organ} in the current image. Using last slice instead.")
        slice_index = img_data.shape[1] - 1

    img_slice = img_data[:, slice_index, :].T
    seg_slice = seg_data[:, slice_index, :].T
    wrong_seg_slice = wrong_seg_data[:, slice_index, :].T

    img_slice_flipped = np.fliplr(img_slice)
    seg_slice_flipped = np.fliplr(seg_slice)
    wrong_mask_flipped = np.fliplr(wrong_seg_slice)

    # Only plot if the mask is not all zeros
    if not np.any(seg_slice_flipped > 0):
        print(f"Mask is all zeros for {organ} at slice {slice_index}, skipping plot.")
        return

    # Compute boundaries
    dilated_mask = binary_dilation(seg_slice_flipped > 0, iterations=10)
    eroded_mask = binary_erosion(seg_slice_flipped > 0, iterations=5)

    # colors
    contour_color = 'yellow'
    overlay_cmap = 'summer'

    fig, axes = plt.subplots(3, 5, figsize=(16, 9))  # 3 rows, 4 columns

    # Outline
    plot_original(axes[0, 0], img_slice_flipped, f"{organ}")
    plot_image_with_contour(axes[0, 1], img_slice_flipped, seg_slice_flipped, contour_color, 'Outline')
    plot_image_with_contour(axes[0, 2], img_slice_flipped, dilated_mask, contour_color, 'Outline Oversized')
    plot_image_with_contour(axes[0, 3], img_slice_flipped, eroded_mask, contour_color, 'Outline Undersized')
    plot_image_with_contour(axes[0, 4], img_slice_flipped, wrong_mask_flipped, contour_color, 'Outline Wrong mask')


    # Overlay
    axes[1, 0].axis('off')
    plot_image_with_overlay(axes[1, 1], img_slice_flipped, seg_slice_flipped, overlay_cmap, 'Overlay')
    plot_image_with_overlay(axes[1, 2], img_slice_flipped, dilated_mask, overlay_cmap, 'Overlay Oversized')
    plot_image_with_overlay(axes[1, 3], img_slice_flipped, eroded_mask, overlay_cmap, 'Overlay Undersized')
    plot_image_with_overlay(axes[1, 4], img_slice_flipped, wrong_mask_flipped, overlay_cmap, 'Overlay Wrong mask')


    # Heatmap overlays
    axes[2, 0].axis('off')
    plot_mask_heatmap_overlay(axes[2, 1], img_slice_flipped, seg_slice_flipped, title='Heatmap')
    plot_mask_heatmap_overlay(axes[2, 2], img_slice_flipped, dilated_mask, title='Heatmap Oversized')
    plot_mask_heatmap_overlay(axes[2, 3], img_slice_flipped, eroded_mask, title='Heatmap Undersized')
    plot_mask_heatmap_overlay(axes[2, 4], img_slice_flipped, wrong_mask_flipped, title='Heatmap Wrong mask')

    plt.tight_layout()
    fig.savefig(f'{output_dir}/summary_coronal_y_{slice_index}.png', bbox_inches='tight')
    #plt.show()

    for i in range(3):  # 3 rows
        for j in range(5):  # 5 columns
            ax = axes[i, j]
            # Skip axes that are turned off, if any
            if not ax.get_visible():
                continue
            # Get the title of the subplot
            title = ax.get_title()
            # Clean up the title string for use in filenames
            safe_title = title.replace(' ', '_').replace('/', '_')
            # Format the filename with organ and title
            filename = f"{output_dir}/{organ}_{safe_title}.png"
            # Get the extent of the axis
            extent = ax.get_window_extent().transformed(fig.dpi_scale_trans.inverted())
            # Save the subplot
            fig.savefig(filename, bbox_inches=extent)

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
        wrong_organ = wrong_organs[idx]
        wrong_segmentation_path = f"Totalsegmentator/{file}/segmentations/{wrong_organ}.nii.gz"

        # Load correct organ segmentation
        if not os.path.exists(segmentation_path):
            print(f"Segmentation for {organ} in {file} not found, skipping.")
            continue
        seg = nib.load(segmentation_path)
        seg_data = seg.get_fdata()

        # Load wrong organ segmentation
        if not os.path.exists(wrong_segmentation_path):
            print(f"Wrong segmentation for {wrong_organ} in {file} not found, skipping.")
            wrong_seg_data = None
        else:
            wrong_seg = nib.load(wrong_segmentation_path)
            wrong_seg_data = wrong_seg.get_fdata()

        output_dir = f'png_images/{file}/{organ}'
        os.makedirs(output_dir, exist_ok=True)

        # Save all coronal slices
        save_coronal_slices(img_data, seg_data, output_dir)

        # Save the summary figure for the specified coronal slice
        #save_mid_image(img_data, seg_data,wrong_seg_data, output_dir, organ, slice_index)

