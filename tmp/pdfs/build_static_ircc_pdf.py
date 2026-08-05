from pathlib import Path

from PIL import Image, ImageOps
from reportlab.lib.pagesizes import letter
from reportlab.pdfgen import canvas


WORK_DIR = Path("/private/tmp/codex-study-permit.b1Tkcr")
SCREEN_DIR = WORK_DIR / "screens"
OUTPUT_PDF = WORK_DIR / "Application for a study permit - normal.pdf"
CONTACT_SHEET = WORK_DIR / "verification-contact-sheet.png"
CROP_BOX = (1238, 336, 2446, 1900)


cropped_pages: list[Path] = []
preview_pages: list[Image.Image] = []

for page_number in range(1, 7):
    source = SCREEN_DIR / f"window-{page_number}.png"
    page = Image.open(source).convert("RGB").crop(CROP_BOX)
    page_path = WORK_DIR / f"static-page-{page_number}.png"
    page.save(page_path, "PNG", optimize=True)
    cropped_pages.append(page_path)

    thumbnail = page.copy()
    thumbnail.thumbnail((302, 391), Image.Resampling.LANCZOS)
    thumbnail = ImageOps.expand(thumbnail, border=2, fill="black")
    preview_pages.append(thumbnail)

pdf = canvas.Canvas(str(OUTPUT_PDF), pagesize=letter, pageCompression=1)
page_width, page_height = letter
for page_path in cropped_pages:
    pdf.drawImage(
        str(page_path),
        0,
        0,
        width=page_width,
        height=page_height,
        preserveAspectRatio=True,
        anchor="c",
    )
    pdf.showPage()
pdf.save()

sheet = Image.new("RGB", (612, 1185), "white")
positions = [(0, 0), (306, 0), (0, 395), (306, 395), (0, 790), (306, 790)]
for preview, position in zip(preview_pages, positions):
    sheet.paste(preview, position)
sheet.save(CONTACT_SHEET, "PNG")

print(OUTPUT_PDF)
print(CONTACT_SHEET)
