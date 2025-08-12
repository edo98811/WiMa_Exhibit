import numpy as np
import nibabel as nib
import os
import matplotlib.pyplot as plt
import pandas as pd

"""
id: int (unique id of the image)
path: str (relative path to the image), 
organ: str (which organ is here segmented), 
mask_type: str (which mask is it, the right one, wrong organ, too small...), 
visual_type: str ( which visualization, outline, filled...), 
correct: bool, 
patient_id: patient ID 
"""

files = ['s1404', 's1350', 's0726']
organs = ['heart', 'stomach', 'liver', 'kidney', 'lung']
wrong_organs = ['lung_upper_lobe_left', 'kidney_left', 'spleen', 'spleen', 'heart']
wrong_map = dict(zip(organs, wrong_organs))

BASE_PNG_DIR = r"C:\Users\alickofa\AppData\Local\Programs\Python\Python313\.vscode\WiMa\png_images"
GALLERY_FIG_DIR = "gallery_figures"
os.makedirs(GALLERY_FIG_DIR, exist_ok=True)

# combine the masks 
lung_mask_files = [
    "lung_upper_lobe_left.nii.gz",
    "lung_upper_lobe_right.nii.gz",
    "lung_lower_lobe_left.nii.gz",
    "lung_lower_lobe_right.nii.gz",
    "lung_middle_lobe_right.nii.gz"
]
kidney_mask_files = [
    "kidney_right.nii.gz", 
    "kidney_left.nii.gz", 
    "kidney_cyst_right.nii.gz", 
    "kidney_cyst_left.nii.gz"
]
organ_masks = {
    "lung": lung_mask_files, 
    "kidney": kidney_mask_files, 
    "heart": ["heart.nii.gz"],
    "liver": ["liver.nii.gz"],
    "stomach": ["stomach.nii.gz"],
    "lung_upper_lobe_left": ["lung_upper_lobe_left.nii.gz"],
    "spleen": ["spleen.nii.gz"],
    "kidney_left": ["kidney_left.nii.gz"],
}

def combine_masks(mask_files, base_path):
    """
    combine the masks for each organ 
    """
    combined_mask = None
    for mask_name in mask_files:
        mask_path = os.path.join(base_path, mask_name)
        if os.path.exists(mask_path):
            mask_data = nib.load(mask_path).get_fdata()
            combined_mask = mask_data if combined_mask is None else (combined_mask + mask_data)
        else:
            print(f"[Info] Maske nicht gefunden: {mask_path}")
    if combined_mask is None:
        print("[Warn] Keine Maske gefunden, überspringe.")
        return None
    return (combined_mask > 0).astype(np.uint8)

def get_largest_slice(mask_bin):
    areas = [np.sum(mask_bin[:, y, :]) for y in range(mask_bin.shape[1])]
    idx = int(np.argmax(areas))
    print(f"Largest coronal slice @ {idx} with {int(areas[idx])} px.")
    return idx

def clamp(idx, dim_y):
    """
    Ensures that an index stays within the valid range (0 to dim_y - 1) to prevent out-of-bounds errors.
    """
    return max(0, min(dim_y - 1, int(idx)))

# save the slice-overlay
def save_single_overlay(img_data, mask_bin, file_id, organ_name, slice_idx, filename_stem):
    out_dir = os.path.join(BASE_PNG_DIR, file_id, organ_name)
    os.makedirs(out_dir, exist_ok=True)
    img_slice  = img_data[:, slice_idx, :]
    mask_slice = mask_bin[:, slice_idx, :]
    plt.figure(figsize=(5, 4))
    plt.imshow(img_slice.T, cmap='gray', origin='lower')
    plt.contour(mask_slice.T, levels=[0.5], colors='yellow', linewidths=1)
    plt.axis('off')
    out_path = os.path.join(out_dir, f"{filename_stem}_y_{slice_idx}.png")
    plt.savefig(out_path, bbox_inches='tight', dpi=150)
    plt.close()
    return out_path  # absoluter Pfad

# display all three images (correct organ, correct organ with wrong slice, wrong organ)
def save_triple_figure(img_data, idx_main, mask_correct, organ,
                       mask_wrong, wrong_organ, file_id, idx_wrong):
    dim_y = mask_correct.shape[1]
    idx_shift = clamp(idx_main + 10, dim_y)

    # Slices
    img_main  = img_data[:, idx_main, :]
    img_shift = img_data[:, idx_shift, :]
    img_wrong = img_data[:, idx_wrong, :] 

    m_main  = mask_correct[:, idx_main, :]
    m_shift = mask_correct[:, idx_shift, :]
    m_wrong = mask_wrong[:, idx_wrong, :] 

    plt.figure(figsize=(15, 4))
    # (1) correct
    ax = plt.subplot(1, 3, 1)
    ax.imshow(img_main.T, cmap='gray', origin='lower')
    ax.contour(m_main.T, levels=[0.5], colors='yellow', linewidths=1)
    ax.set_title(f"{organ}\nSlice: {idx_main}\nCorrect: True", fontsize=8)
    ax.axis('off')
    # (2) shifted correct organ
    ax = plt.subplot(1, 3, 2)
    ax.imshow(img_shift.T, cmap='gray', origin='lower')
    ax.contour(m_shift.T, levels=[0.5], colors='yellow', linewidths=1)
    ax.set_title(f"{organ} (shift +10)\nSlice: {idx_shift}\nCorrect: False", fontsize=8)
    ax.axis('off')
    # (3) wrong organ with max. expansion 
    ax = plt.subplot(1, 3, 3)
    ax.imshow(img_wrong.T, cmap='gray', origin='lower')
    ax.contour(m_wrong.T, levels=[0.5], colors='yellow', linewidths=1)
    ax.set_title(f"{wrong_organ}\nSlice: {idx_wrong}\nCorrect: False", fontsize=8)
    ax.axis('off')

    plt.suptitle(f"Patient {file_id} — {organ}", fontsize=10)
    plt.tight_layout(rect=[0, 0, 1, 0.92])
    out_path = os.path.join(GALLERY_FIG_DIR, f"{file_id}_{organ}_triple.png")
    plt.savefig(out_path, bbox_inches='tight', dpi=150)
    plt.close()
    return out_path

results = []
# save the information in gallery_slices.csv
gallery_rows = [] 
# create unique ids for the images 
uid = 1

for file in files:
    print(f'\n==> Patient {file}')
    organ_path = fr"C:\Users\alickofa\AppData\Local\Programs\Python\Python313\.vscode\WiMa\Totalsegmentator_dataset_small_v201\{file}\ct.nii.gz"
    base_path  = fr"C:\Users\alickofa\AppData\Local\Programs\Python\Python313\.vscode\WiMa\Totalsegmentator_dataset_small_v201\{file}\segmentations"

    if not os.path.exists(organ_path):
        print(f"[Warn] CT fehlt: {organ_path}; skip.")
        continue

    img = nib.load(organ_path)
    img_data = img.get_fdata()

    for organ in organs:
        print(f"  - {organ}")
        mask_files_correct = organ_masks.get(organ)
        # correct mask with the max. expansion slice 
        mask_correct = combine_masks(organ_masks[organ], base_path)
        if mask_correct is None:
            continue
        max_idx_correct = get_largest_slice(mask_correct)

        # wrong organ 
        wrong_organ = wrong_map.get(organ)
        if wrong_organ is None or wrong_organ not in organ_masks:
            print(f"[Warn] Kein Mapping/Masken für wrong organ '{wrong_organ}' bei {organ}; skip.")
            continue

        mask_wrong = combine_masks(organ_masks[wrong_organ], base_path)
        if mask_wrong is None or np.sum(mask_wrong) == 0:
            print(f"[Warn] Maske für {wrong_organ} leer oder fehlt bei {file}; skip.")
            continue

        # max. slice for the wrong organ 
        max_idx_wrong = get_largest_slice(mask_wrong)

        # excaption: for liver and stomach specific slice number are used for displaying the wrong organ 
        # usage of fixed slices (clamp function) 
        if organ == "liver" and wrong_organ == "spleen":
            max_idx_wrong = clamp(105, mask_wrong.shape[1])
        elif organ == "stomach" and wrong_organ == "kidney_left":
            max_idx_wrong = clamp(115, mask_wrong.shape[1])

        # save the images (korrekt / korrekt+10 / falsches Organ)
        idx_shift = clamp(max_idx_correct + 10, mask_correct.shape[1])

        p1 = save_single_overlay(img_data, mask_correct, file, organ, max_idx_correct, "correct_slice")
        p2 = save_single_overlay(img_data, mask_correct, file, organ, idx_shift, "correct_shifted_10")
        p3 = save_single_overlay(img_data, mask_wrong, file, wrong_organ, max_idx_wrong, "wrong_organ_max_slice")

        # relative paths for CSV-file (relativ zu BASE_PNG_DIR)
        def to_rel(p_abs):
            try:
                return os.path.relpath(p_abs, BASE_PNG_DIR)
            except Exception:
                return p_abs

        gallery_rows += [
            {
                "id": uid, "path": to_rel(p1), "organ": organ,
                "mask_type": "correct_slice", "visual_type": "outline", "correct": True,
                "patient_id": file
            },
            {
                "id": uid+1, "path": to_rel(p2), "organ": organ,
                "mask_type": "correct_shifted_10", "visual_type": "outline", "correct": False,
                "patient_id": file
            },
            {
                "id": uid+2, "path": to_rel(p3), "organ": wrong_organ,
                "mask_type": "wrong_organ_same_slice", "visual_type": "outline", "correct": False,
                "patient_id": file
            },
        ]
        uid += 3

        # save the three images as one 
        triple_png = save_triple_figure(
        img_data, max_idx_correct, mask_correct, organ,
        mask_wrong, wrong_organ, file, max_idx_wrong
        )

        results.append({
            'patient_ID': file,
            'organ': organ,
            'max_slice_index': max_idx_correct,
            'wrong_slice_index': idx_shift,
            'wrong_organ_max_slice_index': max_idx_wrong,
            'wrong_organ_used': wrong_organ,
            'triple_png_path': triple_png
        })

# create the csv file and save it 
if results:
    pd.DataFrame(results).to_csv("info_of_slices.csv", sep=';', index=False)
    print(f"[OK] info_of_slices.csv aktualisiert ({len(results)} Zeilen).")

if gallery_rows:
    pd.DataFrame(gallery_rows, columns=[
        "id","path","organ","mask_type","visual_type","correct","patient_id"
    ]).to_csv("gallery_slices.csv", index=False)
    print(f"[OK] gallery_slices.csv geschrieben ({len(gallery_rows)} Einträge).")
else:
    print("[Info] Keine gallery_slices-Einträge erzeugt.")
