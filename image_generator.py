# image_generator.py — توليد صور باستخدام بايثون ومكتبة Pillow
# التشغيل: pip install pillow  ثم  python image_generator.py

from PIL import Image, ImageDraw, ImageFont
import os
import random


def ensure_dir(path: str) -> None:
    """إنشاء المجلد إذا لم يكن موجوداً."""
    if not os.path.exists(path):
        os.makedirs(path)


def random_color() -> tuple:
    """لون عشوائي RGB."""
    return (random.randint(0, 255), random.randint(0, 255), random.randint(0, 255))


def generate_solid_color(width: int, height: int, color: tuple, output_path: str) -> None:
    """صورة بلون واحد."""
    img = Image.new("RGB", (width, height), color)
    img.save(output_path)
    print(f"[✓] تم حفظ صورة لونية: {output_path}")


def generate_gradient(width: int, height: int, output_path: str) -> None:
    """صورة تدرج لوني من أعلى لأسفل."""
    img = Image.new("RGB", (width, height))
    draw = ImageDraw.Draw(img)

    for y in range(height):
        r = int(255 * (y / height))
        g = int(128 * (1 - y / height))
        b = 100
        draw.line([(0, y), (width, y)], fill=(r, g, b))

    img.save(output_path)
    print(f"[✓] تم حفظ صورة تدرج: {output_path}")


def generate_with_text(width: int, height: int, text: str, output_path: str) -> None:
    """صورة تحتوي على نص مكتوب."""
    img = Image.new("RGB", (width, height), (30, 30, 30))
    draw = ImageDraw.Draw(img)

    try:
        font = ImageFont.truetype("arial.ttf", 40)
    except Exception:
        font = ImageFont.load_default()

    # حساب مكان النص في الوسط
    bbox = draw.textbbox((0, 0), text, font=font)
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]
    x = (width - text_w) // 2
    y = (height - text_h) // 2

    draw.text((x, y), text, font=font, fill=(255, 255, 255))
    img.save(output_path)
    print(f"[✓] تم حفظ صورة بنص: {output_path}")


def generate_shapes(width: int, height: int, output_path: str) -> None:
    """صورة تحتوي على أشكال هندسية عشوائية."""
    img = Image.new("RGB", (width, height), (240, 240, 240))
    draw = ImageDraw.Draw(img)

    for _ in range(20):
        shape_type = random.choice(["rect", "ellipse", "line"])
        x1 = random.randint(0, width)
        y1 = random.randint(0, height)
        x2 = random.randint(0, width)
        y2 = random.randint(0, height)
        color = random_color()

        if shape_type == "rect":
            draw.rectangle([x1, y1, x2, y2], fill=color, outline=(0, 0, 0))
        elif shape_type == "ellipse":
            draw.ellipse([x1, y1, x2, y2], fill=color, outline=(0, 0, 0))
        else:
            draw.line([x1, y1, x2, y2], fill=color, width=3)

    img.save(output_path)
    print(f"[✓] تم حفظ صورة أشكال: {output_path}")


def main() -> None:
    output_folder = "generated_images"
    ensure_dir(output_folder)

    # أمثلة على التوليد
    generate_solid_color(400, 300, (70, 130, 180), f"{output_folder}/solid_blue.png")
    generate_gradient(600, 400, f"{output_folder}/gradient.png")
    generate_with_text(500, 300, "مرحباً بك في Faisal", f"{output_folder}/text_image.png")
    generate_shapes(500, 500, f"{output_folder}/shapes.png")

    print("\nتم الانتهاء من توليد جميع الصور في مجلد:", output_folder)


if __name__ == "__main__":
    main()