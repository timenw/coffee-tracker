#!/usr/bin/env python3
"""
Generate coffee culture app icon for '咖了么'.
Design: Deep coffee brown background + golden coffee bean + steam + cup outline.
"""
import struct
import zlib
import math

def create_png(width, height, color_fn):
    raw = b''
    for y in range(height):
        raw += b'\x00'
        for x in range(width):
            r, g, b, a = color_fn(x, y, width, height)
            raw += bytes([r, g, b, a])
    
    def chunk(ctype, data):
        c = ctype + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)
    
    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw))
    png += chunk(b'IEND', b'')
    return png

def coffee_icon(x, y, w, h):
    """Coffee cup with bean and steam on deep brown background."""
    cx, cy = w // 2, h // 2
    
    # Background: deep coffee brown with rounded corners
    border = 4
    corner_r = border + 2
    corners = [
        (border, border), (w-border, border),
        (border, h-border), (w-border, h-border)
    ]
    in_corner = False
    for corner in corners:
        if math.sqrt((x - corner[0])**2 + (y - corner[1])**2) > corner_r:
            if (x < border and y < border) or (x >= w-border and y < border) or \
               (x < border and y >= h-border) or (x >= w-border and y >= h-border):
                in_corner = True
                break
    if in_corner:
        return (0, 0, 0, 0)
    
    # Radial gradient background
    dist = math.sqrt((x - cx)**2 + (y - cy)**2)
    max_dist = math.sqrt(cx**2 + cy**2)
    t = dist / max_dist
    bg_r = int(90 - t * 30)   # 60-90
    bg_g = int(50 - t * 20)   # 30-50
    bg_b = int(30 - t * 15)   # 15-30
    
    # Coffee cup shape (trapezoid body + handle)
    cup_top = int(h * 0.22)
    cup_bottom = int(h * 0.72)
    cup_left = int(w * 0.25)
    cup_right = int(w * 0.65)
    cup_wider_bottom = 8  # cup is wider at top
    
    in_cup = (cup_left - cup_wider_bottom <= x <= cup_right + cup_wider_bottom and 
              cup_top <= y <= cup_bottom)
    
    # Cup body taper
    cup_progress = (y - cup_top) / max(1, cup_bottom - cup_top)
    current_left = cup_left - int(cup_wider_bottom * cup_progress)
    current_right = cup_right + int(cup_wider_bottom * cup_progress)
    
    if current_left <= x <= current_right and cup_top <= y <= cup_bottom:
        # Cup color: cream/white
        cup_t = (x - current_left) / max(1, current_right - current_left)
        highlight = max(0, 1 - abs(cup_t - 0.3) * 2) * 0.3
        r = min(255, int(240 * (0.7 + highlight)))
        g = min(255, int(230 * (0.7 + highlight)))
        b = min(255, int(210 * (0.7 + highlight)))
        
        # Cup outline
        on_edge = (x - current_left < 2 or current_right - x < 2 or 
                   y - cup_top < 2 or cup_bottom - y < 2)
        if on_edge:
            r, g, b = int(r * 0.5), int(g * 0.4), int(b * 0.3)
        
        return (r, g, b, 255)
    
    # Cup handle
    handle_cx = int(w * 0.72)
    handle_cy = int(h * 0.47)
    handle_rx = int(w * 0.1)
    handle_ry = int(h * 0.15)
    handle_dist = ((x - handle_cx) / max(1, handle_rx))**2 + ((y - handle_cy) / max(1, handle_ry))**2
    if handle_dist < 1.0 and handle_dist > 0.5:
        return (200, 180, 150, 255)
    
    # Steam wisps (3 curves)
    steam_color = (255, 255, 255, 60)
    for i, offset in enumerate([-12, 0, 12]):
        steam_cx = cx + offset
        steam_phase = (y - int(h * 0.1)) / max(1, int(h * 0.12))
        if 0 < steam_phase < 1:
            wave = math.sin(steam_phase * math.pi * 2 + i * 1.5) * 8
            steam_x = int(steam_cx + wave)
            if abs(x - steam_x) < 3 and y < cup_top:
                alpha = int(80 * (1 - steam_phase))
                return (255, 255, 255, alpha)
    
    # Coffee bean (small, decorative, bottom left)
    bean_cx = int(w * 0.18)
    bean_cy = int(h * 0.82)
    bean_rx = int(w * 0.08)
    bean_rx2 = int(h * 0.05)
    bean_dist = ((x - bean_cx) / max(1, bean_rx))**2 + ((y - bean_cy) / max(1, bean_rx2))**2
    
    if bean_dist < 1.0:
        # Bean color: dark roasted brown
        bean_t = (x - bean_cx + bean_rx) / max(1, bean_rx * 2)
        bean_shade = 0.6 + bean_t * 0.3
        r = int(120 * bean_shade)
        g = int(70 * bean_shade)
        b = int(40 * bean_shade)
        
        # Bean crease
        if abs(y - bean_cy) < 2 and bean_cx - 2 < x < bean_cx + 2:
            r, g, b = int(r * 0.5), int(g * 0.5), int(b * 0.5)
        
        return (r, g, b, 255)
    
    # Small golden circle (like a coffee cherry) top right
    cherry_cx = int(w * 0.8)
    cherry_cy = int(h * 0.2)
    cherry_r = int(w * 0.06)
    cherry_dist = math.sqrt((x - cherry_cx)**2 + (y - cherry_cy)**2)
    if cherry_dist < cherry_r:
        if cherry_dist > cherry_r - 2:
            return (200, 150, 50, 255)  # Gold ring
        return (180, 50, 50, 220)  # Red cherry
    
    return (bg_r, bg_g, bg_b, 255)


# Generate icons for all density buckets
sizes = {
    'mdpi': 48,
    'hdpi': 72,
    'xhdpi': 96,
    'xxhdpi': 144,
    'xxxhdpi': 192
}

output_dir = '/root/coffee-tracker/android/app/src/main/res'
import os

for density, size in sizes.items():
    png_data = create_png(size, size, coffee_icon)
    
    path = os.path.join(output_dir, f'mipmap-{density}', 'ic_launcher.png')
    with open(path, 'wb') as f:
        f.write(png_data)
    print(f'Created {path} ({size}x{size}, {len(png_data)} bytes)')
    
    path_round = os.path.join(output_dir, f'mipmap-{density}', 'ic_launcher_round.png')
    with open(path_round, 'wb') as f:
        f.write(png_data)
    print(f'Created {path_round} ({size}x{size})')

print('\nAll coffee icons generated!')
