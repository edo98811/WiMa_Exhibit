#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import numpy as np
import nibabel as nib
import matplotlib.pyplot as plt
from matplotlib.colors import ListedColormap, Normalize
from scipy.ndimage import binary_dilation, binary_erosion, shift, rotate, zoom, center_of_mass
import os

files = ['s1404', 's1350', 's0726']
organs = ['heart', 'stomach', 'liver', 'kidney_left', 'lung_upper_lobe_left']
wrong_organs = [ 'lung_upper_lobe_left', 'kidney_left', 'spleen', 'spleen', 'heart']
coronal_slice_index = [120, 125, 130, 125, 124]  # Each index matches the organ in 'organs'

def plot_original(ax, img, title):
    ax.imshow(img, cmap='gray', origin='lower')
    ax.set_title(title)
    ax.axis('off')

def plot_image_with_contour(ax, img, mask, color, title):
    ax.imshow(img, cmap='gray', origin='lower')
    ax.contour(mask, levels=[0.5], colors=color, linewidths=1)
    ax.set_title(title, fontsize=10)
    ax.axis('off')

def plot_image_with_overlay(ax, img, mask, cmap, title, opacity =1):
    ax.imshow(img, cmap='gray', origin='lower')
    alpha_mask = np.zeros_like(mask, dtype=float)
    alpha_mask[mask > 0] = opacity
    ax.imshow(mask, cmap=cmap, alpha=alpha_mask, origin='lower')
    ax.set_title(title, fontsize=10)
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
    ax.set_title(title, fontsize=10)
    ax.axis('off')

def plot_image_with_hatched_outline(ax, img, mask, cmap, title, hatch='/////////', outline_color='yellow',
                                    outline_width=0.1, hatch_linewidth=0.1):
    ax.imshow(img, cmap='gray', origin='lower')

    if np.any(mask):
        # Convert cmap if needed
        if isinstance(cmap, str):
            cmap_obj = plt.get_cmap(cmap)
        else:
            cmap_obj = cmap

        norm = Normalize(vmin=mask.min(), vmax=mask.max())
        hatch_color = cmap_obj(norm(mask.max()))

        # Hatched fill with no facecolor
        c = ax.contourf(mask, levels=[0.5, mask.max() + 1],colors='none', hatches=[hatch], origin='lower')

        # Apply thinner hatch edge color
        for collection in c.collections:
            collection.set_edgecolor(hatch_color)
            collection.set_linewidth(hatch_linewidth)

    ax.set_title(title, fontsize=10)
    ax.axis('off')

def save_individual_subplots(fig, axes, output_dir, organ):
    for i in range(3):  # 3 rows
        for j in range(5):  # 5 columns
            ax = axes[i, j]
            if not ax.get_visible():
                continue
            title = ax.get_title()
            safe_title = title.replace(' ', '_').replace('/', '_')
            filename = f"{output_dir}/{organ}_{safe_title}.png"
            extent = ax.get_window_extent().transformed(fig.dpi_scale_trans.inverted())
            fig.savefig(filename, bbox_inches=extent)

def displace_segment(seg_slice_flipped):
    # Get a random angle (in radians, 0 to 2*pi)
    theta = np.random.uniform(0, 2 * np.pi)

    # git .Compute the shift in x and y directions (20 pixels along theta)
    dx = 20 * np.cos(theta)
    dy = 20 * np.sin(theta)

    # 3. Shift the entire mask by (dy, dx)
    # Note: shift=[dy, dx] because the first axis is rows (y), the second is columns (x)
    mask_displaced = shift(seg_slice_flipped, shift=[dy, dx], order=0, mode='constant', cval=0)

    return mask_displaced

def create_subplots(img_data, seg_data, wrong_seg_data, output_dir, organ, slice_index):
    if slice_index >= img_data.shape[1]:
        print(f"Warning: y={slice_index} is out of bounds for {organ} in the current image. Using last slice instead.")
        slice_index = img_data.shape[1] - 1

    img_slice = img_data[:, slice_index, :].T
    seg_slice = seg_data[:, slice_index, :].T
    wrong_seg_slice = wrong_seg_data[:, slice_index, :].T

    img_slice_flipped = np.fliplr(img_slice)
    seg_slice_flipped = np.fliplr(seg_slice)
    wrong_mask_flipped = np.fliplr(wrong_seg_slice)
    seg_slice_displaced = displace_segment (seg_slice_flipped) # Code from Fatma
    
    '''
    # Only plot if the mask is not all zeros
    # to be replaced by code from fatma that identifies only slices with masks
    if not np.any(seg_slice_flipped > 0):
        print(f"Mask is all zeros for {organ} at slice {slice_index}, skipping plot.")
        return
    '''
    
    # Compute boundaries
    dilated_mask = binary_dilation(seg_slice_flipped > 0, iterations=10)
    eroded_mask = binary_erosion(seg_slice_flipped > 0, iterations=5)

    # colors
    contour_color = 'yellow'
    overlay_cmap = 'summer'

    fig, axes = plt.subplots(5, 6, figsize=(16, 12))

    # Outline
    plot_original(axes[0, 0], img_slice_flipped, f"{organ}")
    plot_image_with_contour(axes[0, 1], img_slice_flipped, seg_slice_flipped, contour_color, 'Outline')
    plot_image_with_contour(axes[0, 2], img_slice_flipped, dilated_mask, contour_color, 'Outline Oversized')
    plot_image_with_contour(axes[0, 3], img_slice_flipped, eroded_mask, contour_color, 'Outline Undersized')
    plot_image_with_contour(axes[0, 4], img_slice_flipped, wrong_mask_flipped, contour_color, 'Outline Wrong mask')
    #plot_image_with_contour(axes[0, 5], img_slice_flipped, seg_slice_displaced, contour_color, 'Outline displaced')# Code from Fatma


    # Overlay transparent
    axes[1, 0].axis('off')
    plot_image_with_overlay(axes[1, 1], img_slice_flipped, seg_slice_flipped, overlay_cmap, 'Overlay',opacity =0.5)
    plot_image_with_overlay(axes[1, 2], img_slice_flipped, dilated_mask, overlay_cmap, 'Overlay Oversized', opacity =0.5)
    plot_image_with_overlay(axes[1, 3], img_slice_flipped, eroded_mask, overlay_cmap, 'Overlay Undersized',opacity = 0.5)
    plot_image_with_overlay(axes[1, 4], img_slice_flipped, wrong_mask_flipped, overlay_cmap, 'Overlay Wrong mask', opacity = 0.5)
    #plot_image_with_overlay(axes[1, 5], img_slice_flipped, seg_slice_displaced, overlay_cmap, 'Overlay displaced', opacity = 0.5)

    # Overlay opaque
    axes[2, 0].axis('off')
    plot_image_with_overlay(axes[2, 1], img_slice_flipped, seg_slice_flipped, overlay_cmap, 'Overlay')
    plot_image_with_overlay(axes[2, 2], img_slice_flipped, dilated_mask, overlay_cmap, 'Overlay Oversized')
    plot_image_with_overlay(axes[2, 3], img_slice_flipped, eroded_mask, overlay_cmap, 'Overlay Undersized')
    plot_image_with_overlay(axes[2, 4], img_slice_flipped, wrong_mask_flipped, overlay_cmap, 'Overlay Wrong mask')
    #plot_image_with_overlay(axes[2, 5], img_slice_flipped, seg_slice_displaced, overlay_cmap, 'Overlay displaced')


    # Heatmap overlays
    axes[3, 0].axis('off')
    plot_mask_heatmap_overlay(axes[3, 1], img_slice_flipped, seg_slice_flipped, title='Heatmap')
    plot_mask_heatmap_overlay(axes[3, 2], img_slice_flipped, dilated_mask, title='Heatmap Oversized')
    plot_mask_heatmap_overlay(axes[3, 3], img_slice_flipped, eroded_mask, title='Heatmap Undersized')
    plot_mask_heatmap_overlay(axes[3, 4], img_slice_flipped, wrong_mask_flipped, title='Heatmap Wrong mask')
    #plot_mask_heatmap_overlay(axes[3, 5], img_slice_flipped, seg_slice_displaced, title='Heatmap displaced')

    # Overlay hatched (striped pattern )
    axes[4, 0].axis('off')
    plot_image_with_hatched_outline(axes[4, 1], img_slice_flipped, seg_slice_flipped, overlay_cmap, 'Overlay hatched')
    plot_image_with_hatched_outline(axes[4, 2], img_slice_flipped, dilated_mask, overlay_cmap, 'Overlay Oversized hatched')
    plot_image_with_hatched_outline(axes[4, 3], img_slice_flipped, eroded_mask, overlay_cmap, 'Overlay Undersized hatched')
    plot_image_with_hatched_outline(axes[4, 4], img_slice_flipped, wrong_mask_flipped, overlay_cmap, 'Overlay Wrong hatched')
    #plot_image_with_hatched_outline(axes[4, 5], img_slice_flipped, seg_slice_displaced, overlay_cmap, 'Overlay displaced')

    plt.tight_layout()
    fig.savefig(f'{output_dir}/summary_coronal_y_{slice_index}.png', bbox_inches='tight')
    plt.show()
    return fig, axes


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

        # Save the summary figure for the specified coronal slice
        result = create_subplots(img_data, seg_data, wrong_seg_data, output_dir, organ, slice_index)
        if result is None:
            print("Error: create_subplots returned None. Check function logic or input data.")
        else:
            ig, axes = result
            
        #save_individual_subplots(fig, axes, output_dir, organ)

