# ponytail: chỉ hỗ trợ tập con SVG dùng trong design/svg (path + linearGradient userSpaceOnUse).
import sys, re, xml.etree.ElementTree as ET
NS = '{http://www.w3.org/2000/svg}'
def color(c, op=None):
    c = c.lstrip('#').upper()
    a = '' if op is None else '%02X' % round(float(op) * 255)
    return '#' + a + c
src, dst = sys.argv[1], sys.argv[2]
root = ET.parse(src).getroot()
vb = root.get('viewBox').split()
grads = {g.get('id'): g for g in root.iter(NS + 'linearGradient')}
name = src.split('/')[-1]
out = ['<?xml version="1.0" encoding="utf-8"?>',
       f'<!-- Sinh từ design/svg/{name}. Sửa SVG rồi chạy lại svg2vd. -->',
       '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
       '    xmlns:aapt="http://schemas.android.com/aapt"',
       f'    android:width="{root.get("width")}dp" android:height="{root.get("height")}dp"',
       f'    android:viewportWidth="{vb[2]}" android:viewportHeight="{vb[3]}">']
for p in root.iter(NS + 'path'):
    attrs = [f'android:pathData="{p.get("d")}"']
    fill, inner = p.get('fill', '#000000'), ''
    if fill.startswith('url('):
        g = grads[re.search(r'#([^)]+)', fill).group(1)]
        stops = ''.join(f'<item android:offset="{s.get("offset")}" android:color="{color(s.get("stop-color"), s.get("stop-opacity"))}"/>' for s in g.iter(NS + 'stop'))
        inner = (f'<aapt:attr name="android:fillColor"><gradient android:type="linear" android:startX="{g.get("x1")}" android:startY="{g.get("y1")}" '
                 f'android:endX="{g.get("x2")}" android:endY="{g.get("y2")}">{stops}</gradient></aapt:attr>')
    elif fill != 'none':
        attrs.append(f'android:fillColor="{color(fill)}"')
    if p.get('fill-opacity'): attrs.append(f'android:fillAlpha="{p.get("fill-opacity")}"')
    if p.get('stroke'):
        attrs += [f'android:strokeColor="{color(p.get("stroke"))}"', f'android:strokeWidth="{p.get("stroke-width", "1")}"']
    out.append('    <path ' + ' '.join(attrs) + ('>' + inner + '</path>' if inner else '/>'))
out.append('</vector>')
open(dst, 'w').write('\n'.join(out) + '\n')
