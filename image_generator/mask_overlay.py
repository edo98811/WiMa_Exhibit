import numpy as np
import nibabel as nib
import os
import matplotlib.pyplot as plt
import pandas as pd

files = ['s1404']#, 's1350', 's0726']
organs = ['heart', 'stomach', 'liver', 'kidney', 'lung']
wrong_organs = [ 'lung_upper_lobe_left', 'kidney_left', 'spleen', 'spleen', 'heart']


# list of the lungs masks 
lung_mask_files = [
    "lung_upper_lobe_left.nii.gz",
    "lung_upper_lobe_right.nii.gz",
    "lung_lower_lobe_left.nii.gz",
    "lung_lower_lobe_right.nii.gz",
    "lung_middle_lobe_right.nii.gz"
]


# list of the kidney masks 
kidney_mask_files = [
    "kidney_right.nii.gz", 
    "kidney_left.nii.gz", 
    "kidney_cyst_right.nii.gz", 
    "kidney_cyst_left.nii.gz"
]

organ_masks ={
    "lung": lung_mask_files, 
    "kidney": kidney_mask_files, 
    "heart": ["heart.nii.gz"],
    "liver": ["liver.nii.gz"],
    "stomach": ["stomach.nii.gz"]
}

def combine_masks(mask_files, base_path): 
    # combine masks
    combined_mask = None
    for mask_name in mask_files:
        mask_path = os.path.join(base_path, mask_name)
        if os.path.exists(mask_path):
            mask_data = nib.load(mask_path).get_fdata()
            if combined_mask is None:
                combined_mask = mask_data
            else:
                combined_mask += mask_data
        else:
            print(f"mask not found in: {mask_path}")
    
    if combined_mask is None:
        print("mask not found, skipping.")
        return None
    
    # transform into a binary mask (1 = organ, 0 = background)
    combined_mask = (combined_mask > 0).astype(np.uint8)

    return combined_mask
    

def get_largest_slice(combined_mask): #mask has to be binary 
    slice_areas = []
    for y in range(combined_mask.shape[1]): 
        area = np.sum(combined_mask[:, y, :])  # number of pixels in slice y
        slice_areas.append(area)

    # Größten Index finden
    max_slice_index = np.argmax(slice_areas)
    max_area = slice_areas[max_slice_index]
    print(f"Largest expansion in coronal slice at index {max_slice_index} with {max_area} pixels.")
    return max_slice_index


def visualize_save_images(combined_mask, organ, img_data, file):
    # extract slice with the biggest area 
    coronal_slice_index = get_largest_slice(combined_mask)
    coronal_img_slice = img_data[:, coronal_slice_index, :]
    coronal_mask_slice = combined_mask[:, coronal_slice_index, :]

    # Visualisierung
    plt.figure(figsize=(10, 5))
    plt.subplot(1, 2, 1)
    plt.imshow(coronal_img_slice.T, cmap='gray', origin='lower')
    plt.title(f'CT - {file}')
    plt.axis('off')

    plt.subplot(1, 2, 2)
    plt.imshow(coronal_img_slice.T, cmap='gray', origin='lower')
    #plt.imshow(coronal_mask_slice.T, cmap='Reds', alpha=0.5, origin='lower')
    plt.contour(coronal_mask_slice.T, levels=[0.5], colors='yellow', linewidths=1)
    plt.title(f'CT + {organ}mask - {file}')
    plt.axis('off')

    output_path = f"C:\\Users\\alickofa\\AppData\\Local\\Programs\\Python\\Python313\\.vscode\\WiMa\\png_images\\{file}\\{organ}"
    os.makedirs(output_path, exist_ok=True)
    plt.savefig(f'{output_path}\\coronal_y_{coronal_slice_index}.png', bbox_inches='tight')
    plt.close()
    
    print(f"saved in file: {output_path}\\coronal_y_{coronal_slice_index}.png\n")
    return coronal_slice_index
    
results =[]
for file in files:
    print(f'displaying the CT images for following patient {file}')
    # Load the organ (CT) image
    organ_path = f"C:\\Users\\alickofa\\AppData\\Local\\Programs\\Python\\Python313\\.vscode\\WiMa\\Totalsegmentator_dataset_small_v201\\{file}\\ct.nii.gz"
    base_path = f"C:\\Users\\alickofa\\AppData\\Local\\Programs\\Python\\Python313\\.vscode\\WiMa\\Totalsegmentator_dataset_small_v201\\{file}\\segmentations\\"
    
    if not os.path.exists(organ_path):
        print(f"CT image for {file} not found, skipping.")
        continue

    img = nib.load(organ_path)
    img_data = img.get_fdata()

    for organ in organs:
        print(f"  Processing organ: {organ}")

        mask_files = organ_masks.get(organ)

        if organ == "lung":
            combined_mask= combine_masks(mask_files, base_path=base_path)
            max_slice_index = visualize_save_images(combined_mask, organ, img_data, file)
        elif organ == "kidney":
            combined_mask= combine_masks(mask_files,  base_path=base_path)
            max_slice_index= visualize_save_images(combined_mask, organ, img_data, file)
        else:
            combined_mask= combine_masks(mask_files,  base_path=base_path)
            max_slice_index= visualize_save_images(combined_mask, organ, img_data, file)
        
        wrong_slice_index = max_slice_index - 15

        results.append({
            'patient_ID': file,
            'organ': organ,
            'max_slice_index': max_slice_index,
            'wrong_slice_index': wrong_slice_index, 
            'wrong_organ_max_slice_index': max_slice_index
        })

    if combined_mask is None:
            continue
    
    df = pd.DataFrame(results)
    df.to_csv("info_of_slices.csv", sep=';', index=False)

    

