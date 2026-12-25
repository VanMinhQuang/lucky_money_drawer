# Làm to một file WAV 16-bit: chuẩn hoá đỉnh + nén mềm tanh.
# Dùng cho SFX có sẵn (mp3): afconvert -f WAVE -d LEI16 in.mp3 a.wav
#   python3 boost.py a.wav b.wav 2.0 && afconvert -f m4af -d aac -b 128000 b.wav out.m4a
import math, struct, sys, wave
src, dst, drive = sys.argv[1], sys.argv[2], float(sys.argv[3])
r = wave.open(src)
p = r.getparams()
d = struct.unpack('<%dh' % (p.nframes * p.nchannels), r.readframes(p.nframes))
peak = max(1, max(abs(x) for x in d))
k = math.tanh(drive)
w = wave.open(dst, 'wb')
w.setparams(p)
w.writeframes(struct.pack('<%dh' % len(d), *(int(math.tanh(drive * x / peak) / k * 0.97 * 32767) for x in d)))
w.close()
