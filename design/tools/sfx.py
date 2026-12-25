# Tổng hợp SFX ngắn (mono 22.05kHz 16-bit) bằng stdlib, không cần file ngoài.
import math, random, struct, sys, wave
SR = 22050
random.seed(7)
def save(name, xs, drive=3.0):
    # Nén mềm (tanh): đẩy độ to cảm nhận lên nhiều dB mà đỉnh vẫn không vỡ tiếng.
    peak = max(1e-9, max(abs(x) for x in xs))
    k = math.tanh(drive)
    w = wave.open(f'{sys.argv[1]}/{name}.wav', 'wb')
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes(b''.join(struct.pack('<h', int(math.tanh(drive * x / peak) / k * 0.97 * 32767)) for x in xs))
    w.close()
def buf(sec): return [0.0] * int(SR * sec)
def knock(xs, at, freqs, decay, noise=0.3, gain=1.0):
    s = int(at * SR)
    for i in range(int(SR * decay * 6)):
        if s + i >= len(xs): break
        t = i / SR; env = math.exp(-t / decay)
        v = sum(math.sin(2 * math.pi * f * t) for f in freqs) / len(freqs)
        xs[s + i] += gain * env * (v + noise * (random.random() * 2 - 1) * math.exp(-t / (decay / 3)))
def lowpass(xs, a):
    y, out = 0.0, []
    for x in xs: y += a * (x - y); out.append(y)
    return out
# lạch cạch thẻ tre va nhau
r = buf(0.16)
for k in range(4): knock(r, 0.005 + k * 0.035 + random.random() * 0.01, [random.uniform(1700, 3200), random.uniform(900, 1400)], 0.006, 0.5, random.uniform(0.6, 1))
save('stick_rattle', r)
# thẻ rơi chạm đất: cộc + nảy nhẹ
d = buf(0.45)
knock(d, 0.0, [620, 1380, 2300], 0.02, 0.6, 1.0)
knock(d, 0.14, [700, 1500], 0.012, 0.4, 0.45)
knock(d, 0.23, [760, 1600], 0.008, 0.3, 0.2)
save('stick_drop', d)
# sột soạt cào lớp bạc
n = [random.random() * 2 - 1 for _ in range(int(SR * 0.09))]
hp = [n[i] - (n[i - 1] if i else 0) for i in range(len(n))]
save('scratch', [x * math.sin(math.pi * i / len(hp)) ** 0.6 for i, x in enumerate(hp)])
# vút: nhiễu lọc thấp, cutoff quét lên rồi xuống
ln = int(SR * 0.42); y, wh = 0.0, []
for i in range(ln):
    p = i / ln; a = 0.02 + 0.25 * math.sin(math.pi * p)
    y += a * ((random.random() * 2 - 1) - y)
    wh.append(y * math.sin(math.pi * p) ** 1.5)
save('whoosh', wh)
# leng keng khi lộ số tiền (2 nốt chuông)
c = buf(0.9)
knock(c, 0.0, [1318.5, 2637, 3955], 0.12, 0.0, 0.8)
knock(c, 0.11, [1760, 3520, 5280], 0.16, 0.0, 1.0)
save('chime', c, 1.5)
