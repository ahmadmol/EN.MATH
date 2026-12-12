using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.IO;
using System.Runtime.InteropServices;

class Program {
    static void Main(string[] args) {
        string srcDir = args[0];
        string dstDir = args[1];
        Directory.CreateDirectory(dstDir);
        foreach (string file in Directory.GetFiles(srcDir, "companion_*.jpg")) {
            string name = Path.GetFileNameWithoutExtension(file) + ".png";
            string dst = Path.Combine(dstDir, name);
            Process(file, dst, 384, 48);
            Console.WriteLine(name);
        }
    }

    static void Process(string src, string dst, int maxW, int tol) {
        using (Bitmap srcImg = new Bitmap(src)) {
            double scale = Math.Min(1.0, maxW / (double)srcImg.Width);
            int w = (int)Math.Round(srcImg.Width * scale);
            int h = (int)Math.Round(srcImg.Height * scale);
            using (Bitmap work = new Bitmap(w, h, PixelFormat.Format32bppArgb)) {
                using (Graphics g = Graphics.FromImage(work)) {
                    g.InterpolationMode = InterpolationMode.HighQualityBicubic;
                    g.DrawImage(srcImg, 0, 0, w, h);
                }
                BitmapData data = work.LockBits(new Rectangle(0, 0, w, h), ImageLockMode.ReadWrite, PixelFormat.Format32bppArgb);
                int stride = data.Stride;
                byte[] bytes = new byte[Math.Abs(stride) * h];
                Marshal.Copy(data.Scan0, bytes, 0, bytes.Length);

                long sumR = 0, sumG = 0, sumB = 0, count = 0;
                int stepX = Math.Max(1, w / 40);
                int stepY = Math.Max(1, h / 40);
                int i;
                for (i = 0; i < w; i += stepX) {
                    Sample(bytes, stride, i, 0, ref sumR, ref sumG, ref sumB, ref count);
                    Sample(bytes, stride, i, h - 1, ref sumR, ref sumG, ref sumB, ref count);
                }
                for (i = 0; i < h; i += stepY) {
                    Sample(bytes, stride, 0, i, ref sumR, ref sumG, ref sumB, ref count);
                    Sample(bytes, stride, w - 1, i, ref sumR, ref sumG, ref sumB, ref count);
                }
                int avgR = (int)(sumR / count);
                int avgG = (int)(sumG / count);
                int avgB = (int)(sumB / count);

                bool[] visited = new bool[w * h];
                int[] q = new int[w * h];
                int qh = 0, qt = 0;
                for (i = 0; i < w; i++) {
                    Enq(visited, q, ref qt, w, h, i, 0);
                    Enq(visited, q, ref qt, w, h, i, h - 1);
                }
                for (i = 0; i < h; i++) {
                    Enq(visited, q, ref qt, w, h, 0, i);
                    Enq(visited, q, ref qt, w, h, w - 1, i);
                }

                while (qh < qt) {
                    int idx = q[qh++];
                    int x = idx % w;
                    int y = idx / w;
                    int p = y * stride + x * 4;
                    int b = bytes[p];
                    int gch = bytes[p + 1];
                    int r = bytes[p + 2];
                    double d = Math.Sqrt((r - avgR) * (r - avgR) + (gch - avgG) * (gch - avgG) + (b - avgB) * (b - avgB));
                    bool bright = r > 235 && gch > 235 && b > 235;
                    if (d <= tol || bright) {
                        int a;
                        if (d <= tol * 0.55 || (r > 248 && gch > 248 && b > 248)) a = 0;
                        else a = Math.Max(0, Math.Min(255, (int)(255 * ((d - tol * 0.55) / (tol * 0.45)))));
                        bytes[p + 3] = (byte)a;
                        Enq(visited, q, ref qt, w, h, x + 1, y);
                        Enq(visited, q, ref qt, w, h, x - 1, y);
                        Enq(visited, q, ref qt, w, h, x, y + 1);
                        Enq(visited, q, ref qt, w, h, x, y - 1);
                    }
                }

                Marshal.Copy(bytes, 0, data.Scan0, bytes.Length);
                work.UnlockBits(data);
                work.Save(dst, ImageFormat.Png);
                Color c0 = work.GetPixel(0, 0);
                Color cm = work.GetPixel(w / 2, h / 2);
                Console.WriteLine("  " + w + "x" + h + " cornerA=" + c0.A + " midA=" + cm.A + " kb=" + (new FileInfo(dst).Length / 1024.0).ToString("F1"));
            }
        }
    }

    static void Sample(byte[] bytes, int stride, int x, int y, ref long sumR, ref long sumG, ref long sumB, ref long count) {
        int i = y * stride + x * 4;
        sumB += bytes[i];
        sumG += bytes[i + 1];
        sumR += bytes[i + 2];
        count++;
    }

    static void Enq(bool[] visited, int[] q, ref int qt, int w, int h, int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return;
        int idx = y * w + x;
        if (visited[idx]) return;
        visited[idx] = true;
        q[qt++] = idx;
    }
}
