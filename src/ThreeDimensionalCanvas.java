// Decompiled by Jad v1.5.8f. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 

public class ThreeDimensionalCanvas extends Drawable {

	static final int CLASSIC_PROJECTION_SCALE = 512;
	/**
	 * Widest screen x and x span the 16.16 fixed point edge walkers hold without overflowing.
	 */
	static final int MAX_EDGE_X = 32767;
	private static final int MAX_SPLIT_DEPTH = 32;
	private static final int FITS = -1;
	private static final int OUTSIDE = -2;
	static int projectionScale = CLASSIC_PROJECTION_SCALE;
	private static int splitDepth;

	public static boolean lowMemory = true;
	public static boolean jagged = true;
	public static boolean hClip;
	public static boolean aBoolean1529;
	public static int anInt1531;
	public static int halfParentWidth;
	public static int halfParentHeight;
	public static int divTable[];
	public static int divTable2[];
	public static int sineTable[];
	public static int cosineTable[];
	public static int lineOffsets[];
	public static int loadedTextures;
	public static IndexedSprite textures[] = new IndexedSprite[50];
	public static boolean aBooleanArray1541[] = new boolean[50];
	public static int anIntArray1542[] = new int[50];
	public static int textureBufferSize;
	public static int texelPool[][];
	public static int activeTexels[][] = new int[50][];
	public static int anIntArray1546[] = new int[50];
	public static int anInt1547;
	public static int anIntArray1548[] = new int[0x10000];
	public static int anIntArrayArray1549[][] = new int[50][];

	static {
		divTable = new int[2048];
		divTable2 = new int[2048];
		sineTable = new int[2048];
		cosineTable = new int[2048];
		for (int i = 1; i < 2048; i++) {
            divTable[i] = 32768 / i;
        }

		for (int j = 1; j < 2048; j++) {
            divTable2[j] = 0x10000 / j;
        }

		for (int k = 0; k < 2048; k++) {
			sineTable[k] = (int) (65536D * Math.sin(k * 0.0030679614999999999D));
			cosineTable[k] = (int) (65536D * Math.cos(k * 0.0030679614999999999D));
		}
	}

	static int rasterReciprocal(int[] table, int groups) {
		return groups < table.length ? table[groups] : 32768 / groups;
	}

	public static void unload() {
		ParallelRasterizer.shutdown();
		divTable = null;
		divTable = null;
		sineTable = null;
		cosineTable = null;
		lineOffsets = null;
		textures = null;
		aBooleanArray1541 = null;
		anIntArray1542 = null;
		texelPool = null;
		activeTexels = null;
		anIntArray1546 = null;
		anIntArray1548 = null;
		anIntArrayArray1549 = null;
	}

	public static void setup493() {
		lineOffsets = new int[Drawable.height];
		for (int j = 0; j < Drawable.height; j++) {
            lineOffsets[j] = Drawable.width * j;
        }

		halfParentWidth = Drawable.width / 2;
		halfParentHeight = Drawable.height / 2;
	}

	public static void init3D(int width, int height) {
		lineOffsets = new int[height];
		for (int l = 0; l < height; l++) {
            lineOffsets[l] = width * l;
        }
		halfParentWidth = width / 2;
		halfParentHeight = height / 2;
	}

	public static void clearTexels() {
		ParallelRasterizer.flushBeforeTextureChange();
		texelPool = null;
		for (int i = 0; i < 50; i++) {
            activeTexels[i] = null;
        }
	}

	public static void initTextureBufferPool(int i) {
		if (texelPool == null) {
			textureBufferSize = i;
			if (lowMemory) {
                texelPool = new int[textureBufferSize][16384];
            } else {
                texelPool = new int[textureBufferSize][0x10000];
            }
			for (int k = 0; k < 50; k++) {
                activeTexels[k] = null;
            }
		}
	}

	public static void unpackTextures(Archive archive) {
		ParallelRasterizer.flushBeforeTextureChange();
		loadedTextures = 0;
		for (int k = 0; k < 50; k++) {
            try {
                textures[k] = new IndexedSprite(archive, String.valueOf(k), 0);
                if (lowMemory && textures[k].width_1522 == 128) {
                    textures[k].method485(0);
                } else {
                    textures[k].method486(true);
                }
                loadedTextures++;
            } catch (Exception _ex) {
            }
        }

	}

	public static int getTextureAverageColor(int i) {
		if (anIntArray1542[i] != 0) {
            return anIntArray1542[i];
        }
		int k = 0;
		int l = 0;
		int i1 = 0;
		int j1 = anIntArrayArray1549[i].length;
		for (int k1 = 0; k1 < j1; k1++) {
			k += anIntArrayArray1549[i][k1] >> 16 & 0xff;
			l += anIntArrayArray1549[i][k1] >> 8 & 0xff;
			i1 += anIntArrayArray1549[i][k1] & 0xff;
		}
		int l1 = (k / j1 << 16) + (l / j1 << 8) + i1 / j1;
		l1 = gammaCorrect(l1, 1.3999999999999999D);
		if (l1 == 0) {
            l1 = 1;
        }
		anIntArray1542[i] = l1;
		return l1;
	}

	public static void pushTexture(int i) {
        ParallelRasterizer.flushBeforeTextureChange();
        if (activeTexels[i] != null) {
            texelPool[textureBufferSize++] = activeTexels[i];
            activeTexels[i] = null;
        }
    }

	public static int[] getTexels(int i) {
		anIntArray1546[i] = anInt1547++;
		if (activeTexels[i] != null)
			return activeTexels[i];
		int ai[];
		if (textureBufferSize > 0) {
			ai = texelPool[--textureBufferSize];
			texelPool[textureBufferSize] = null;
		} else {
			int j = 0;
			int k = -1;
			for (int l = 0; l < loadedTextures; l++)
				if (activeTexels[l] != null && (anIntArray1546[l] < j || k == -1)) {
					j = anIntArray1546[l];
					k = l;
				}

			ai = activeTexels[k];
			activeTexels[k] = null;
		}
		activeTexels[i] = ai;
		IndexedSprite texture = textures[i];
		int ai1[] = anIntArrayArray1549[i];
		if (lowMemory) {
			aBooleanArray1541[i] = false;
			for (int i1 = 0; i1 < 4096; i1++) {
				int i2 = ai[i1] = ai1[texture.pixels_1516[i1]] & 0xf8f8ff;
				if (i2 == 0)
					aBooleanArray1541[i] = true;
				ai[4096 + i1] = i2 - (i2 >>> 3) & 0xf8f8ff;
				ai[8192 + i1] = i2 - (i2 >>> 2) & 0xf8f8ff;
				ai[12288 + i1] = i2 - (i2 >>> 2) - (i2 >>> 3) & 0xf8f8ff;
			}
		} else {
			if (texture.width_1518 == 64) {
				for (int j1 = 0; j1 < 128; j1++) {
					for (int j2 = 0; j2 < 128; j2++)
						ai[j2 + (j1 << 7)] = ai1[texture.pixels_1516[(j2 >> 1) + ((j1 >> 1) << 6)]];

				}
			} else {
				for (int k1 = 0; k1 < 16384; k1++)
					ai[k1] = ai1[texture.pixels_1516[k1]];

			}
			aBooleanArray1541[i] = false;
			for (int l1 = 0; l1 < 16384; l1++) {
				ai[l1] &= 0xf8f8ff;
				int k2 = ai[l1];
				if (k2 == 0)
					aBooleanArray1541[i] = true;
				ai[16384 + l1] = k2 - (k2 >>> 3) & 0xf8f8ff;
				ai[32768 + l1] = k2 - (k2 >>> 2) & 0xf8f8ff;
				ai[49152 + l1] = k2 - (k2 >>> 2) - (k2 >>> 3) & 0xf8f8ff;
			}

		}
		return ai;
	}

	public static void initColorTable(double d, byte byte0) {
		ParallelRasterizer.flushBeforeTextureChange();
		d += Math.random() * 0.029999999999999999D - 0.014999999999999999D;
		int i = 0;
		for (int j = 0; j < 512; j++) {
			double d1 = (j / 8) / 64D + 0.0078125D;
			double d2 = (j & 7) / 8D + 0.0625D;
			for (int j1 = 0; j1 < 128; j1++) {
				double d3 = j1 / 128D;
				double d4 = d3;
				double d5 = d3;
				double d6 = d3;
				if (d2 != 0.0D) {
					double d7;
					if (d3 < 0.5D)
						d7 = d3 * (1.0D + d2);
					else
						d7 = (d3 + d2) - d3 * d2;
					double d8 = 2D * d3 - d7;
					double d9 = d1 + 0.33333333333333331D;
					if (d9 > 1.0D)
						d9--;
					double d10 = d1;
					double d11 = d1 - 0.33333333333333331D;
					if (d11 < 0.0D)
						d11++;
					if (6D * d9 < 1.0D)
						d4 = d8 + (d7 - d8) * 6D * d9;
					else if (2D * d9 < 1.0D)
						d4 = d7;
					else if (3D * d9 < 2D)
						d4 = d8 + (d7 - d8) * (0.66666666666666663D - d9) * 6D;
					else
						d4 = d8;
					if (6D * d10 < 1.0D)
						d5 = d8 + (d7 - d8) * 6D * d10;
					else if (2D * d10 < 1.0D)
						d5 = d7;
					else if (3D * d10 < 2D)
						d5 = d8 + (d7 - d8) * (0.66666666666666663D - d10) * 6D;
					else
						d5 = d8;
					if (6D * d11 < 1.0D)
						d6 = d8 + (d7 - d8) * 6D * d11;
					else if (2D * d11 < 1.0D)
						d6 = d7;
					else if (3D * d11 < 2D)
						d6 = d8 + (d7 - d8) * (0.66666666666666663D - d11) * 6D;
					else
						d6 = d8;
				}
				int k1 = (int) (d4 * 256D);
				int l1 = (int) (d5 * 256D);
				int i2 = (int) (d6 * 256D);
				int j2 = (k1 << 16) + (l1 << 8) + i2;
				j2 = gammaCorrect(j2, d);
				if (j2 == 0)
					j2 = 1;
				anIntArray1548[i++] = j2;
			}

		}

		for (int k = 0; k < 50; k++)
			if (textures[k] != null) {
				int ai[] = textures[k].pixelColours_1517;
				anIntArrayArray1549[k] = new int[ai.length];
				for (int i1 = 0; i1 < ai.length; i1++) {
					anIntArrayArray1549[k][i1] = gammaCorrect(ai[i1], d);
					if ((anIntArrayArray1549[k][i1] & 0xf8f8ff) == 0 && i1 != 0)
						anIntArrayArray1549[k][i1] = 1;
				}

			}

		if (byte0 == 6)
			byte0 = 0;
		else
			return;
		for (int l = 0; l < 50; l++) {
            pushTexture(l);
        }
	}

	public static int gammaCorrect(int i, double d) {
		double d1 = (i >> 16) / 256D;
		double d2 = (i >> 8 & 0xff) / 256D;
		double d3 = (i & 0xff) / 256D;
		d1 = Math.pow(d1, d);
		d2 = Math.pow(d2, d);
		d3 = Math.pow(d3, d);
		int j = (int) (d1 * 256D);
		int k = (int) (d2 * 256D);
		int l = (int) (d3 * 256D);
		return (j << 16) + (k << 8) + l;
	}

	/**
	 * Returns {@link #FITS} when a triangle fits the 16.16 fixed point edge walkers. Otherwise returns
	 * {@link #OUTSIDE} when it misses the drawing area, or the widest edge to split it at: 0 for A-B, 1 for B-C and
	 * 2 for C-A.
	 */
	private static int oversizedEdge(int yA, int yB, int yC, int xA, int xB, int xC) {
		int minX = Math.min(xA, Math.min(xB, xC));
		int maxX = Math.max(xA, Math.max(xB, xC));
		if (minX >= -MAX_EDGE_X && maxX <= MAX_EDGE_X && (long) maxX - minX <= MAX_EDGE_X)
			return FITS;
		if (maxX < 0 || minX > Drawable.lastPixelX || Math.max(yA, Math.max(yB, yC)) < 0
				|| Math.min(yA, Math.min(yB, yC)) >= Drawable.endY || splitDepth >= MAX_SPLIT_DEPTH)
			return OUTSIDE;
		long ab = Math.abs((long) xA - xB);
		long bc = Math.abs((long) xB - xC);
		long ca = Math.abs((long) xC - xA);
		return ab >= bc && ab >= ca ? 0 : bc >= ca ? 1 : 2;
	}

	/**
	 * Draws a triangle too wide for the edge walkers as two halves split at the midpoint of its widest edge, which
	 * {@link #oversizedEdge} chose. Colours are interpolated linearly, as the rasterizer interpolates them.
	 */
	private static void splitGouraudTriangle(int edge, int yA, int yB, int yC, int xA, int xB, int xC, int cA, int cB,
			int cC) {
		if (edge == 1) {
			splitGouraudTriangle(0, yB, yC, yA, xB, xC, xA, cB, cC, cA);
			return;
		}
		if (edge == 2) {
			splitGouraudTriangle(0, yC, yA, yB, xC, xA, xB, cC, cA, cB);
			return;
		}
		int y = midpoint(yA, yB);
		int x = midpoint(xA, xB);
		int c = midpoint(cA, cB);
		splitDepth++;
		try {
			gouraudTriangle(yA, y, yC, xA, x, xC, cA, c, cC);
			gouraudTriangle(y, yB, yC, x, xB, xC, c, cB, cC);
		} finally {
			splitDepth--;
		}
	}

	private static void splitFlatTriangle(int edge, int yA, int yB, int yC, int xA, int xB, int xC, int color) {
		if (edge == 1) {
			splitFlatTriangle(0, yB, yC, yA, xB, xC, xA, color);
			return;
		}
		if (edge == 2) {
			splitFlatTriangle(0, yC, yA, yB, xC, xA, xB, color);
			return;
		}
		int y = midpoint(yA, yB);
		int x = midpoint(xA, xB);
		splitDepth++;
		try {
			flatTriangle(yA, y, yC, xA, x, xC, color);
			flatTriangle(y, yB, yC, x, xB, xC, color);
		} finally {
			splitDepth--;
		}
	}

	/**
	 * Splits a textured triangle like {@link #splitGouraudTriangle}. The texture is mapped from the unchanged camera
	 * space basis, so only the screen vertices and their shading change.
	 */
	private static void splitTextureTriangle(int edge, int yA, int yB, int yC, int xA, int xB, int xC, int cA, int cB,
			int cC, int pX, int mX, int nX, int pY, int mY, int nY, int pZ, int mZ, int nZ, int texture) {
		if (edge == 1) {
			splitTextureTriangle(0, yB, yC, yA, xB, xC, xA, cB, cC, cA, pX, mX, nX, pY, mY, nY, pZ, mZ, nZ, texture);
			return;
		}
		if (edge == 2) {
			splitTextureTriangle(0, yC, yA, yB, xC, xA, xB, cC, cA, cB, pX, mX, nX, pY, mY, nY, pZ, mZ, nZ, texture);
			return;
		}
		int y = midpoint(yA, yB);
		int x = midpoint(xA, xB);
		int c = midpoint(cA, cB);
		splitDepth++;
		try {
			textureTriangle(yA, y, yC, xA, x, xC, cA, c, cC, pX, mX, nX, pY, mY, nY, pZ, mZ, nZ, texture);
			textureTriangle(y, yB, yC, x, xB, xC, c, cB, cC, pX, mX, nX, pY, mY, nY, pZ, mZ, nZ, texture);
		} finally {
			splitDepth--;
		}
	}

	private static int midpoint(int a, int b) {
		return (int) ((long) a + b >> 1);
	}

	public static void gouraudTriangle(int i, int j, int k, int l, int i1, int j1, int k1, int l1, int i2) {
		int oversized = oversizedEdge(i, j, k, l, i1, j1);
		if (oversized != FITS) {
			if (oversized != OUTSIDE)
				splitGouraudTriangle(oversized, i, j, k, l, i1, j1, k1, l1, i2);
			return;
		}
		if (ParallelRasterizer.recordGouraudTriangle(Drawable.pixels, i, j, k, l, i1, j1, k1, l1, i2))
			return;
		int j2 = 0;
		int k2 = 0;
		if (j != i) {
			j2 = (i1 - l << 16) / (j - i);
			k2 = (l1 - k1 << 15) / (j - i);
		}
		int l2 = 0;
		int i3 = 0;
		if (k != j) {
			l2 = (j1 - i1 << 16) / (k - j);
			i3 = (i2 - l1 << 15) / (k - j);
		}
		int j3 = 0;
		int k3 = 0;
		if (k != i) {
			j3 = (l - j1 << 16) / (i - k);
			k3 = (k1 - i2 << 15) / (i - k);
		}
		if (i <= j && i <= k) {
			if (i >= Drawable.endY)
				return;
			if (j > Drawable.endY)
				j = Drawable.endY;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (j < k) {
				j1 = l <<= 16;
				i2 = k1 <<= 15;
				if (i < 0) {
					j1 -= j3 * i;
					l -= j2 * i;
					i2 -= k3 * i;
					k1 -= k2 * i;
					i = 0;
				}
				i1 <<= 16;
				l1 <<= 15;
				if (j < 0) {
					i1 -= l2 * j;
					l1 -= i3 * j;
					j = 0;
				}
				if (i != j && j3 < j2 || i == j && j3 > l2) {
					k -= j;
					j -= i;
					for (i = lineOffsets[i]; --j >= 0; i += Drawable.width) {
						gouraudRasterSerial(Drawable.pixels, i, j1 >> 16, l >> 16, i2 >> 7, k1 >> 7);
						j1 += j3;
						l += j2;
						i2 += k3;
						k1 += k2;
					}

					while (--k >= 0) {
						gouraudRasterSerial(Drawable.pixels, i, j1 >> 16, i1 >> 16, i2 >> 7, l1 >> 7);
						j1 += j3;
						i1 += l2;
						i2 += k3;
						l1 += i3;
						i += Drawable.width;
					}
					return;
				}
				k -= j;
				j -= i;
				for (i = lineOffsets[i]; --j >= 0; i += Drawable.width) {
					gouraudRasterSerial(Drawable.pixels, i, l >> 16, j1 >> 16, k1 >> 7, i2 >> 7);
					j1 += j3;
					l += j2;
					i2 += k3;
					k1 += k2;
				}

				while (--k >= 0) {
					gouraudRasterSerial(Drawable.pixels, i, i1 >> 16, j1 >> 16, l1 >> 7, i2 >> 7);
					j1 += j3;
					i1 += l2;
					i2 += k3;
					l1 += i3;
					i += Drawable.width;
				}
				return;
			}
			i1 = l <<= 16;
			l1 = k1 <<= 15;
			if (i < 0) {
				i1 -= j3 * i;
				l -= j2 * i;
				l1 -= k3 * i;
				k1 -= k2 * i;
				i = 0;
			}
			j1 <<= 16;
			i2 <<= 15;
			if (k < 0) {
				j1 -= l2 * k;
				i2 -= i3 * k;
				k = 0;
			}
			if (i != k && j3 < j2 || i == k && l2 > j2) {
				j -= k;
				k -= i;
				for (i = lineOffsets[i]; --k >= 0; i += Drawable.width) {
					gouraudRasterSerial(Drawable.pixels, i, i1 >> 16, l >> 16, l1 >> 7, k1 >> 7);
					i1 += j3;
					l += j2;
					l1 += k3;
					k1 += k2;
				}

				while (--j >= 0) {
					gouraudRasterSerial(Drawable.pixels, i, j1 >> 16, l >> 16, i2 >> 7, k1 >> 7);
					j1 += l2;
					l += j2;
					i2 += i3;
					k1 += k2;
					i += Drawable.width;
				}
				return;
			}
			j -= k;
			k -= i;
			for (i = lineOffsets[i]; --k >= 0; i += Drawable.width) {
				gouraudRasterSerial(Drawable.pixels, i, l >> 16, i1 >> 16, k1 >> 7, l1 >> 7);
				i1 += j3;
				l += j2;
				l1 += k3;
				k1 += k2;
			}

			while (--j >= 0) {
				gouraudRasterSerial(Drawable.pixels, i, l >> 16, j1 >> 16, k1 >> 7, i2 >> 7);
				j1 += l2;
				l += j2;
				i2 += i3;
				k1 += k2;
				i += Drawable.width;
			}
			return;
		}
		if (j <= k) {
			if (j >= Drawable.endY)
				return;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (i > Drawable.endY)
				i = Drawable.endY;
			if (k < i) {
				l = i1 <<= 16;
				k1 = l1 <<= 15;
				if (j < 0) {
					l -= j2 * j;
					i1 -= l2 * j;
					k1 -= k2 * j;
					l1 -= i3 * j;
					j = 0;
				}
				j1 <<= 16;
				i2 <<= 15;
				if (k < 0) {
					j1 -= j3 * k;
					i2 -= k3 * k;
					k = 0;
				}
				if (j != k && j2 < l2 || j == k && j2 > j3) {
					i -= k;
					k -= j;
					for (j = lineOffsets[j]; --k >= 0; j += Drawable.width) {
						gouraudRasterSerial(Drawable.pixels, j, l >> 16, i1 >> 16, k1 >> 7, l1 >> 7);
						l += j2;
						i1 += l2;
						k1 += k2;
						l1 += i3;
					}

					while (--i >= 0) {
						gouraudRasterSerial(Drawable.pixels, j, l >> 16, j1 >> 16, k1 >> 7, i2 >> 7);
						l += j2;
						j1 += j3;
						k1 += k2;
						i2 += k3;
						j += Drawable.width;
					}
					return;
				}
				i -= k;
				k -= j;
				for (j = lineOffsets[j]; --k >= 0; j += Drawable.width) {
					gouraudRasterSerial(Drawable.pixels, j, i1 >> 16, l >> 16, l1 >> 7, k1 >> 7);
					l += j2;
					i1 += l2;
					k1 += k2;
					l1 += i3;
				}

				while (--i >= 0) {
					gouraudRasterSerial(Drawable.pixels, j, j1 >> 16, l >> 16, i2 >> 7, k1 >> 7);
					l += j2;
					j1 += j3;
					k1 += k2;
					i2 += k3;
					j += Drawable.width;
				}
				return;
			}
			j1 = i1 <<= 16;
			i2 = l1 <<= 15;
			if (j < 0) {
				j1 -= j2 * j;
				i1 -= l2 * j;
				i2 -= k2 * j;
				l1 -= i3 * j;
				j = 0;
			}
			l <<= 16;
			k1 <<= 15;
			if (i < 0) {
				l -= j3 * i;
				k1 -= k3 * i;
				i = 0;
			}
			if (j2 < l2) {
				k -= i;
				i -= j;
				for (j = lineOffsets[j]; --i >= 0; j += Drawable.width) {
					gouraudRasterSerial(Drawable.pixels, j, j1 >> 16, i1 >> 16, i2 >> 7, l1 >> 7);
					j1 += j2;
					i1 += l2;
					i2 += k2;
					l1 += i3;
				}

				while (--k >= 0) {
					gouraudRasterSerial(Drawable.pixels, j, l >> 16, i1 >> 16, k1 >> 7, l1 >> 7);
					l += j3;
					i1 += l2;
					k1 += k3;
					l1 += i3;
					j += Drawable.width;
				}
				return;
			}
			k -= i;
			i -= j;
			for (j = lineOffsets[j]; --i >= 0; j += Drawable.width) {
				gouraudRasterSerial(Drawable.pixels, j, i1 >> 16, j1 >> 16, l1 >> 7, i2 >> 7);
				j1 += j2;
				i1 += l2;
				i2 += k2;
				l1 += i3;
			}

			while (--k >= 0) {
				gouraudRasterSerial(Drawable.pixels, j, i1 >> 16, l >> 16, l1 >> 7, k1 >> 7);
				l += j3;
				i1 += l2;
				k1 += k3;
				l1 += i3;
				j += Drawable.width;
			}
			return;
		}
		if (k >= Drawable.endY)
			return;
		if (i > Drawable.endY)
			i = Drawable.endY;
		if (j > Drawable.endY)
			j = Drawable.endY;
		if (i < j) {
			i1 = j1 <<= 16;
			l1 = i2 <<= 15;
			if (k < 0) {
				i1 -= l2 * k;
				j1 -= j3 * k;
				l1 -= i3 * k;
				i2 -= k3 * k;
				k = 0;
			}
			l <<= 16;
			k1 <<= 15;
			if (i < 0) {
				l -= j2 * i;
				k1 -= k2 * i;
				i = 0;
			}
			if (l2 < j3) {
				j -= i;
				i -= k;
				for (k = lineOffsets[k]; --i >= 0; k += Drawable.width) {
					gouraudRasterSerial(Drawable.pixels, k, i1 >> 16, j1 >> 16, l1 >> 7, i2 >> 7);
					i1 += l2;
					j1 += j3;
					l1 += i3;
					i2 += k3;
				}

				while (--j >= 0) {
					gouraudRasterSerial(Drawable.pixels, k, i1 >> 16, l >> 16, l1 >> 7, k1 >> 7);
					i1 += l2;
					l += j2;
					l1 += i3;
					k1 += k2;
					k += Drawable.width;
				}
				return;
			}
			j -= i;
			i -= k;
			for (k = lineOffsets[k]; --i >= 0; k += Drawable.width) {
				gouraudRasterSerial(Drawable.pixels, k, j1 >> 16, i1 >> 16, i2 >> 7, l1 >> 7);
				i1 += l2;
				j1 += j3;
				l1 += i3;
				i2 += k3;
			}

			while (--j >= 0) {
				gouraudRasterSerial(Drawable.pixels, k, l >> 16, i1 >> 16, k1 >> 7, l1 >> 7);
				i1 += l2;
				l += j2;
				l1 += i3;
				k1 += k2;
				k += Drawable.width;
			}
			return;
		}
		l = j1 <<= 16;
		k1 = i2 <<= 15;
		if (k < 0) {
			l -= l2 * k;
			j1 -= j3 * k;
			k1 -= i3 * k;
			i2 -= k3 * k;
			k = 0;
		}
		i1 <<= 16;
		l1 <<= 15;
		if (j < 0) {
			i1 -= j2 * j;
			l1 -= k2 * j;
			j = 0;
		}
		if (l2 < j3) {
			i -= j;
			j -= k;
			for (k = lineOffsets[k]; --j >= 0; k += Drawable.width) {
				gouraudRasterSerial(Drawable.pixels, k, l >> 16, j1 >> 16, k1 >> 7, i2 >> 7);
				l += l2;
				j1 += j3;
				k1 += i3;
				i2 += k3;
			}

			while (--i >= 0) {
				gouraudRasterSerial(Drawable.pixels, k, i1 >> 16, j1 >> 16, l1 >> 7, i2 >> 7);
				i1 += j2;
				j1 += j3;
				l1 += k2;
				i2 += k3;
				k += Drawable.width;
			}
			return;
		}
		i -= j;
		j -= k;
		for (k = lineOffsets[k]; --j >= 0; k += Drawable.width) {
			gouraudRasterSerial(Drawable.pixels, k, j1 >> 16, l >> 16, i2 >> 7, k1 >> 7);
			l += l2;
			j1 += j3;
			k1 += i3;
			i2 += k3;
		}

		while (--i >= 0) {
			gouraudRasterSerial(Drawable.pixels, k, j1 >> 16, i1 >> 16, i2 >> 7, l1 >> 7);
			i1 += j2;
			j1 += j3;
			l1 += k2;
			i2 += k3;
			k += Drawable.width;
		}
	}

	public static void gouraudRaster(int ai[], int i, int j, int k, int l, int i1, int j1, int k1) {
		if (ParallelRasterizer.recordGouraud(ai, i, j, k, l, i1, j1, k1))
			return;
		gouraudRasterSerial(ai, i, l, i1, j1, k1);
	}

	private static void gouraudRasterSerial(int ai[], int i, int l, int i1, int j1, int k1) {
		int j;
		int k;
		if (jagged) {
			int l1;
			if (hClip) {
				if (i1 - l > 3)
					l1 = (k1 - j1) / (i1 - l);
				else
					l1 = 0;
				if (i1 > Drawable.lastPixelX)
					i1 = Drawable.lastPixelX;
				if (l < 0) {
					j1 -= l * l1;
					l = 0;
				}
				if (l >= i1)
					return;
				i += l;
				k = i1 - l >> 2;
				l1 <<= 2;
			} else {
				if (l >= i1)
					return;
				i += l;
				k = i1 - l >> 2;
				if (k > 0)
					l1 = (k1 - j1) * rasterReciprocal(divTable, k) >> 15;
				else
					l1 = 0;
			}
			if (anInt1531 == 0) {
				while (--k >= 0) {
					j = anIntArray1548[j1 >> 8];
					j1 += l1;
					ai[i++] = j;
					ai[i++] = j;
					ai[i++] = j;
					ai[i++] = j;
				}
				k = i1 - l & 3;
				if (k > 0) {
					j = anIntArray1548[j1 >> 8];
					do
						ai[i++] = j;
					while (--k > 0);
					return;
				}
			} else {
				int j2 = anInt1531;
				int l2 = 256 - anInt1531;
				while (--k >= 0) {
					j = anIntArray1548[j1 >> 8];
					j1 += l1;
					j = ((j & 0xff00ff) * l2 >> 8 & 0xff00ff) + ((j & 0xff00) * l2 >> 8 & 0xff00);
					ai[i++] = j + ((ai[i] & 0xff00ff) * j2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j2 >> 8 & 0xff00);
					ai[i++] = j + ((ai[i] & 0xff00ff) * j2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j2 >> 8 & 0xff00);
					ai[i++] = j + ((ai[i] & 0xff00ff) * j2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j2 >> 8 & 0xff00);
					ai[i++] = j + ((ai[i] & 0xff00ff) * j2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j2 >> 8 & 0xff00);
				}
				k = i1 - l & 3;
				if (k > 0) {
					j = anIntArray1548[j1 >> 8];
					j = ((j & 0xff00ff) * l2 >> 8 & 0xff00ff) + ((j & 0xff00) * l2 >> 8 & 0xff00);
					do
						ai[i++] = j + ((ai[i] & 0xff00ff) * j2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j2 >> 8 & 0xff00);
					while (--k > 0);
				}
			}
			return;
		}
		if (l >= i1) {
            return;
        }
		int i2 = (k1 - j1) / (i1 - l);
		if (hClip) {
			if (i1 > Drawable.lastPixelX)
				i1 = Drawable.lastPixelX;
			if (l < 0) {
				j1 -= l * i2;
				l = 0;
			}
			if (l >= i1)
				return;
		}
		i += l;
		k = i1 - l;
		if (anInt1531 == 0) {
			do {
				ai[i++] = anIntArray1548[j1 >> 8];
				j1 += i2;
			} while (--k > 0);
			return;
		}
		int k2 = anInt1531;
		int i3 = 256 - anInt1531;
		do {
			j = anIntArray1548[j1 >> 8];
			j1 += i2;
			j = ((j & 0xff00ff) * i3 >> 8 & 0xff00ff) + ((j & 0xff00) * i3 >> 8 & 0xff00);
			ai[i++] = j + ((ai[i] & 0xff00ff) * k2 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * k2 >> 8 & 0xff00);
		} while (--k > 0);
	}

	public static void flatTriangle(int i, int j, int k, int l, int i1, int j1, int k1) {
		int oversized = oversizedEdge(i, j, k, l, i1, j1);
		if (oversized != FITS) {
			if (oversized != OUTSIDE)
				splitFlatTriangle(oversized, i, j, k, l, i1, j1, k1);
			return;
		}
		if (ParallelRasterizer.recordFlatTriangle(Drawable.pixels, i, j, k, l, i1, j1, k1))
			return;
		int l1 = 0;
		if (j != i)
			l1 = (i1 - l << 16) / (j - i);
		int i2 = 0;
		if (k != j)
			i2 = (j1 - i1 << 16) / (k - j);
		int j2 = 0;
		if (k != i)
			j2 = (l - j1 << 16) / (i - k);
		if (i <= j && i <= k) {
			if (i >= Drawable.endY)
				return;
			if (j > Drawable.endY)
				j = Drawable.endY;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (j < k) {
				j1 = l <<= 16;
				if (i < 0) {
					j1 -= j2 * i;
					l -= l1 * i;
					i = 0;
				}
				i1 <<= 16;
				if (j < 0) {
					i1 -= i2 * j;
					j = 0;
				}
				if (i != j && j2 < l1 || i == j && j2 > i2) {
					k -= j;
					j -= i;
					for (i = lineOffsets[i]; --j >= 0; i += Drawable.width) {
						flatRasterSerial(Drawable.pixels, i, k1, j1 >> 16, l >> 16);
						j1 += j2;
						l += l1;
					}

					while (--k >= 0) {
						flatRasterSerial(Drawable.pixels, i, k1, j1 >> 16, i1 >> 16);
						j1 += j2;
						i1 += i2;
						i += Drawable.width;
					}
					return;
				}
				k -= j;
				j -= i;
				for (i = lineOffsets[i]; --j >= 0; i += Drawable.width) {
					flatRasterSerial(Drawable.pixels, i, k1, l >> 16, j1 >> 16);
					j1 += j2;
					l += l1;
				}

				while (--k >= 0) {
					flatRasterSerial(Drawable.pixels, i, k1, i1 >> 16, j1 >> 16);
					j1 += j2;
					i1 += i2;
					i += Drawable.width;
				}
				return;
			}
			i1 = l <<= 16;
			if (i < 0) {
				i1 -= j2 * i;
				l -= l1 * i;
				i = 0;
			}
			j1 <<= 16;
			if (k < 0) {
				j1 -= i2 * k;
				k = 0;
			}
			if (i != k && j2 < l1 || i == k && i2 > l1) {
				j -= k;
				k -= i;
				for (i = lineOffsets[i]; --k >= 0; i += Drawable.width) {
					flatRasterSerial(Drawable.pixels, i, k1, i1 >> 16, l >> 16);
					i1 += j2;
					l += l1;
				}

				while (--j >= 0) {
					flatRasterSerial(Drawable.pixels, i, k1, j1 >> 16, l >> 16);
					j1 += i2;
					l += l1;
					i += Drawable.width;
				}
				return;
			}
			j -= k;
			k -= i;
			for (i = lineOffsets[i]; --k >= 0; i += Drawable.width) {
				flatRasterSerial(Drawable.pixels, i, k1, l >> 16, i1 >> 16);
				i1 += j2;
				l += l1;
			}

			while (--j >= 0) {
				flatRasterSerial(Drawable.pixels, i, k1, l >> 16, j1 >> 16);
				j1 += i2;
				l += l1;
				i += Drawable.width;
			}
			return;
		}
		if (j <= k) {
			if (j >= Drawable.endY)
				return;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (i > Drawable.endY)
				i = Drawable.endY;
			if (k < i) {
				l = i1 <<= 16;
				if (j < 0) {
					l -= l1 * j;
					i1 -= i2 * j;
					j = 0;
				}
				j1 <<= 16;
				if (k < 0) {
					j1 -= j2 * k;
					k = 0;
				}
				if (j != k && l1 < i2 || j == k && l1 > j2) {
					i -= k;
					k -= j;
					for (j = lineOffsets[j]; --k >= 0; j += Drawable.width) {
						flatRasterSerial(Drawable.pixels, j, k1, l >> 16, i1 >> 16);
						l += l1;
						i1 += i2;
					}

					while (--i >= 0) {
						flatRasterSerial(Drawable.pixels, j, k1, l >> 16, j1 >> 16);
						l += l1;
						j1 += j2;
						j += Drawable.width;
					}
					return;
				}
				i -= k;
				k -= j;
				for (j = lineOffsets[j]; --k >= 0; j += Drawable.width) {
					flatRasterSerial(Drawable.pixels, j, k1, i1 >> 16, l >> 16);
					l += l1;
					i1 += i2;
				}

				while (--i >= 0) {
					flatRasterSerial(Drawable.pixels, j, k1, j1 >> 16, l >> 16);
					l += l1;
					j1 += j2;
					j += Drawable.width;
				}
				return;
			}
			j1 = i1 <<= 16;
			if (j < 0) {
				j1 -= l1 * j;
				i1 -= i2 * j;
				j = 0;
			}
			l <<= 16;
			if (i < 0) {
				l -= j2 * i;
				i = 0;
			}
			if (l1 < i2) {
				k -= i;
				i -= j;
				for (j = lineOffsets[j]; --i >= 0; j += Drawable.width) {
					flatRasterSerial(Drawable.pixels, j, k1, j1 >> 16, i1 >> 16);
					j1 += l1;
					i1 += i2;
				}

				while (--k >= 0) {
					flatRasterSerial(Drawable.pixels, j, k1, l >> 16, i1 >> 16);
					l += j2;
					i1 += i2;
					j += Drawable.width;
				}
				return;
			}
			k -= i;
			i -= j;
			for (j = lineOffsets[j]; --i >= 0; j += Drawable.width) {
				flatRasterSerial(Drawable.pixels, j, k1, i1 >> 16, j1 >> 16);
				j1 += l1;
				i1 += i2;
			}

			while (--k >= 0) {
				flatRasterSerial(Drawable.pixels, j, k1, i1 >> 16, l >> 16);
				l += j2;
				i1 += i2;
				j += Drawable.width;
			}
			return;
		}
		if (k >= Drawable.endY)
			return;
		if (i > Drawable.endY)
			i = Drawable.endY;
		if (j > Drawable.endY)
			j = Drawable.endY;
		if (i < j) {
			i1 = j1 <<= 16;
			if (k < 0) {
				i1 -= i2 * k;
				j1 -= j2 * k;
				k = 0;
			}
			l <<= 16;
			if (i < 0) {
				l -= l1 * i;
				i = 0;
			}
			if (i2 < j2) {
				j -= i;
				i -= k;
				for (k = lineOffsets[k]; --i >= 0; k += Drawable.width) {
					flatRasterSerial(Drawable.pixels, k, k1, i1 >> 16, j1 >> 16);
					i1 += i2;
					j1 += j2;
				}

				while (--j >= 0) {
					flatRasterSerial(Drawable.pixels, k, k1, i1 >> 16, l >> 16);
					i1 += i2;
					l += l1;
					k += Drawable.width;
				}
				return;
			}
			j -= i;
			i -= k;
			for (k = lineOffsets[k]; --i >= 0; k += Drawable.width) {
				flatRasterSerial(Drawable.pixels, k, k1, j1 >> 16, i1 >> 16);
				i1 += i2;
				j1 += j2;
			}

			while (--j >= 0) {
				flatRasterSerial(Drawable.pixels, k, k1, l >> 16, i1 >> 16);
				i1 += i2;
				l += l1;
				k += Drawable.width;
			}
			return;
		}
		l = j1 <<= 16;
		if (k < 0) {
			l -= i2 * k;
			j1 -= j2 * k;
			k = 0;
		}
		i1 <<= 16;
		if (j < 0) {
			i1 -= l1 * j;
			j = 0;
		}
		if (i2 < j2) {
			i -= j;
			j -= k;
			for (k = lineOffsets[k]; --j >= 0; k += Drawable.width) {
				flatRasterSerial(Drawable.pixels, k, k1, l >> 16, j1 >> 16);
				l += i2;
				j1 += j2;
			}

			while (--i >= 0) {
				flatRasterSerial(Drawable.pixels, k, k1, i1 >> 16, j1 >> 16);
				i1 += l1;
				j1 += j2;
				k += Drawable.width;
			}
			return;
		}
		i -= j;
		j -= k;
		for (k = lineOffsets[k]; --j >= 0; k += Drawable.width) {
			flatRasterSerial(Drawable.pixels, k, k1, j1 >> 16, l >> 16);
			l += i2;
			j1 += j2;
		}

		while (--i >= 0) {
			flatRasterSerial(Drawable.pixels, k, k1, j1 >> 16, i1 >> 16);
			i1 += l1;
			j1 += j2;
			k += Drawable.width;
		}
	}

	public static void flatRaster(int ai[], int i, int j, int k, int l, int i1) {
		if (ParallelRasterizer.recordFlat(ai, i, j, k, l, i1))
			return;
		flatRasterSerial(ai, i, j, l, i1);
	}

	private static void flatRasterSerial(int ai[], int i, int j, int l, int i1) {
		int k;
		if (hClip) {
			if (i1 > Drawable.lastPixelX)
				i1 = Drawable.lastPixelX;
			if (l < 0)
				l = 0;
		}
		if (l >= i1)
			return;
		i += l;
		k = i1 - l >> 2;
		if (anInt1531 == 0) {
			while (--k >= 0) {
				ai[i++] = j;
				ai[i++] = j;
				ai[i++] = j;
				ai[i++] = j;
			}
			for (k = i1 - l & 3; --k >= 0;)
				ai[i++] = j;

			return;
		}
		int j1 = anInt1531;
		int k1 = 256 - anInt1531;
		j = ((j & 0xff00ff) * k1 >> 8 & 0xff00ff) + ((j & 0xff00) * k1 >> 8 & 0xff00);
		while (--k >= 0) {
			ai[i++] = j + ((ai[i] & 0xff00ff) * j1 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j1 >> 8 & 0xff00);
			ai[i++] = j + ((ai[i] & 0xff00ff) * j1 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j1 >> 8 & 0xff00);
			ai[i++] = j + ((ai[i] & 0xff00ff) * j1 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j1 >> 8 & 0xff00);
			ai[i++] = j + ((ai[i] & 0xff00ff) * j1 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j1 >> 8 & 0xff00);
		}
		for (k = i1 - l & 3; --k >= 0;)
			ai[i++] = j + ((ai[i] & 0xff00ff) * j1 >> 8 & 0xff00ff) + ((ai[i] & 0xff00) * j1 >> 8 & 0xff00);

	}

	public static void textureTriangle(int i, int j, int k, int l, int i1, int j1, int k1, int l1, int i2, int j2, int k2,
									   int l2, int i3, int j3, int k3, int l3, int i4, int j4, int k4) {
		int oversized = oversizedEdge(i, j, k, l, i1, j1);
		if (oversized != FITS) {
			if (oversized != OUTSIDE)
				splitTextureTriangle(oversized, i, j, k, l, i1, j1, k1, l1, i2, j2, k2, l2, i3, j3, k3, l3, i4, j4, k4);
			return;
		}
		int ai[] = getTexels(k4);
		aBoolean1529 = !aBooleanArray1541[k4];
		k2 = j2 - k2;
		j3 = i3 - j3;
		i4 = l3 - i4;
		l2 -= j2;
		k3 -= i3;
		j4 -= l3;
		int l4 = l2 * i3 - k3 * j2 << 14;
		int i5 = textureGradient(k3 * l3 - j4 * i3, 8);
		int j5 = textureGradient(j4 * j2 - l2 * l3, 5);
		int k5 = k2 * i3 - j3 * j2 << 14;
		int l5 = textureGradient(j3 * l3 - i4 * i3, 8);
		int i6 = textureGradient(i4 * j2 - k2 * l3, 5);
		int j6 = j3 * l2 - k2 * k3 << 14;
		int k6 = textureGradient(i4 * k3 - j3 * j4, 8);
		int l6 = textureGradient(k2 * j4 - i4 * l2, 5);
		if (ParallelRasterizer.recordTextureTriangle(Drawable.pixels, ai, i, j, k, l, i1, j1, k1, l1, i2,
				l4, i5, j5, k5, l5, i6, j6, k6, l6))
			return;
		int i7 = 0;
		int j7 = 0;
		if (j != i) {
			i7 = (i1 - l << 16) / (j - i);
			j7 = (l1 - k1 << 16) / (j - i);
		}
		int k7 = 0;
		int l7 = 0;
		if (k != j) {
			k7 = (j1 - i1 << 16) / (k - j);
			l7 = (i2 - l1 << 16) / (k - j);
		}
		int i8 = 0;
		int j8 = 0;
		if (k != i) {
			i8 = (l - j1 << 16) / (i - k);
			j8 = (k1 - i2 << 16) / (i - k);
		}
		if (i <= j && i <= k) {
			if (i >= Drawable.endY)
				return;
			if (j > Drawable.endY)
				j = Drawable.endY;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (j < k) {
				j1 = l <<= 16;
				i2 = k1 <<= 16;
				if (i < 0) {
					j1 -= i8 * i;
					l -= i7 * i;
					i2 -= j8 * i;
					k1 -= j7 * i;
					i = 0;
				}
				i1 <<= 16;
				l1 <<= 16;
				if (j < 0) {
					i1 -= k7 * j;
					l1 -= l7 * j;
					j = 0;
				}
				int k8 = i - halfParentHeight;
				l4 += j5 * k8;
				k5 += i6 * k8;
				j6 += l6 * k8;
				if (i != j && i8 < i7 || i == j && i8 > k7) {
					k -= j;
					j -= i;
					i = lineOffsets[i];
					while (--j >= 0) {
						textureRasterSerial(Drawable.pixels, ai, 0, 0, i, j1 >> 16, l >> 16, i2 >> 8, k1 >> 8,
								l4, k5, j6, i5, l5, k6);
						j1 += i8;
						l += i7;
						i2 += j8;
						k1 += j7;
						i += Drawable.width;
						l4 += j5;
						k5 += i6;
						j6 += l6;
					}
					while (--k >= 0) {
						textureRasterSerial(Drawable.pixels, ai, 0, 0, i, j1 >> 16, i1 >> 16, i2 >> 8, l1 >> 8,
								l4, k5, j6, i5, l5, k6);
						j1 += i8;
						i1 += k7;
						i2 += j8;
						l1 += l7;
						i += Drawable.width;
						l4 += j5;
						k5 += i6;
						j6 += l6;
					}
					return;
				}
				k -= j;
				j -= i;
				i = lineOffsets[i];
				while (--j >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, i, l >> 16, j1 >> 16, k1 >> 8, i2 >> 8, l4,
							k5, j6, i5, l5, k6);
					j1 += i8;
					l += i7;
					i2 += j8;
					k1 += j7;
					i += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				while (--k >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, i, i1 >> 16, j1 >> 16, l1 >> 8, i2 >> 8, l4,
							k5, j6, i5, l5, k6);
					j1 += i8;
					i1 += k7;
					i2 += j8;
					l1 += l7;
					i += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				return;
			}
			i1 = l <<= 16;
			l1 = k1 <<= 16;
			if (i < 0) {
				i1 -= i8 * i;
				l -= i7 * i;
				l1 -= j8 * i;
				k1 -= j7 * i;
				i = 0;
			}
			j1 <<= 16;
			i2 <<= 16;
			if (k < 0) {
				j1 -= k7 * k;
				i2 -= l7 * k;
				k = 0;
			}
			int l8 = i - halfParentHeight;
			l4 += j5 * l8;
			k5 += i6 * l8;
			j6 += l6 * l8;
			if (i != k && i8 < i7 || i == k && k7 > i7) {
				j -= k;
				k -= i;
				i = lineOffsets[i];
				while (--k >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, i, i1 >> 16, l >> 16, l1 >> 8, k1 >> 8, l4,
							k5, j6, i5, l5, k6);
					i1 += i8;
					l += i7;
					l1 += j8;
					k1 += j7;
					i += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				while (--j >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, i, j1 >> 16, l >> 16, i2 >> 8, k1 >> 8, l4,
							k5, j6, i5, l5, k6);
					j1 += k7;
					l += i7;
					i2 += l7;
					k1 += j7;
					i += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				return;
			}
			j -= k;
			k -= i;
			i = lineOffsets[i];
			while (--k >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, i, l >> 16, i1 >> 16, k1 >> 8, l1 >> 8, l4, k5,
						j6, i5, l5, k6);
				i1 += i8;
				l += i7;
				l1 += j8;
				k1 += j7;
				i += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			while (--j >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, i, l >> 16, j1 >> 16, k1 >> 8, i2 >> 8, l4, k5,
						j6, i5, l5, k6);
				j1 += k7;
				l += i7;
				i2 += l7;
				k1 += j7;
				i += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			return;
		}
		if (j <= k) {
			if (j >= Drawable.endY)
				return;
			if (k > Drawable.endY)
				k = Drawable.endY;
			if (i > Drawable.endY)
				i = Drawable.endY;
			if (k < i) {
				l = i1 <<= 16;
				k1 = l1 <<= 16;
				if (j < 0) {
					l -= i7 * j;
					i1 -= k7 * j;
					k1 -= j7 * j;
					l1 -= l7 * j;
					j = 0;
				}
				j1 <<= 16;
				i2 <<= 16;
				if (k < 0) {
					j1 -= i8 * k;
					i2 -= j8 * k;
					k = 0;
				}
				int i9 = j - halfParentHeight;
				l4 += j5 * i9;
				k5 += i6 * i9;
				j6 += l6 * i9;
				if (j != k && i7 < k7 || j == k && i7 > i8) {
					i -= k;
					k -= j;
					j = lineOffsets[j];
					while (--k >= 0) {
						textureRasterSerial(Drawable.pixels, ai, 0, 0, j, l >> 16, i1 >> 16, k1 >> 8, l1 >> 8,
								l4, k5, j6, i5, l5, k6);
						l += i7;
						i1 += k7;
						k1 += j7;
						l1 += l7;
						j += Drawable.width;
						l4 += j5;
						k5 += i6;
						j6 += l6;
					}
					while (--i >= 0) {
						textureRasterSerial(Drawable.pixels, ai, 0, 0, j, l >> 16, j1 >> 16, k1 >> 8, i2 >> 8,
								l4, k5, j6, i5, l5, k6);
						l += i7;
						j1 += i8;
						k1 += j7;
						i2 += j8;
						j += Drawable.width;
						l4 += j5;
						k5 += i6;
						j6 += l6;
					}
					return;
				}
				i -= k;
				k -= j;
				j = lineOffsets[j];
				while (--k >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, j, i1 >> 16, l >> 16, l1 >> 8, k1 >> 8, l4,
							k5, j6, i5, l5, k6);
					l += i7;
					i1 += k7;
					k1 += j7;
					l1 += l7;
					j += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				while (--i >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, j, j1 >> 16, l >> 16, i2 >> 8, k1 >> 8, l4,
							k5, j6, i5, l5, k6);
					l += i7;
					j1 += i8;
					k1 += j7;
					i2 += j8;
					j += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				return;
			}
			j1 = i1 <<= 16;
			i2 = l1 <<= 16;
			if (j < 0) {
				j1 -= i7 * j;
				i1 -= k7 * j;
				i2 -= j7 * j;
				l1 -= l7 * j;
				j = 0;
			}
			l <<= 16;
			k1 <<= 16;
			if (i < 0) {
				l -= i8 * i;
				k1 -= j8 * i;
				i = 0;
			}
			int j9 = j - halfParentHeight;
			l4 += j5 * j9;
			k5 += i6 * j9;
			j6 += l6 * j9;
			if (i7 < k7) {
				k -= i;
				i -= j;
				j = lineOffsets[j];
				while (--i >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, j, j1 >> 16, i1 >> 16, i2 >> 8, l1 >> 8, l4,
							k5, j6, i5, l5, k6);
					j1 += i7;
					i1 += k7;
					i2 += j7;
					l1 += l7;
					j += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				while (--k >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, j, l >> 16, i1 >> 16, k1 >> 8, l1 >> 8, l4,
							k5, j6, i5, l5, k6);
					l += i8;
					i1 += k7;
					k1 += j8;
					l1 += l7;
					j += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				return;
			}
			k -= i;
			i -= j;
			j = lineOffsets[j];
			while (--i >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, j, i1 >> 16, j1 >> 16, l1 >> 8, i2 >> 8, l4, k5,
						j6, i5, l5, k6);
				j1 += i7;
				i1 += k7;
				i2 += j7;
				l1 += l7;
				j += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			while (--k >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, j, i1 >> 16, l >> 16, l1 >> 8, k1 >> 8, l4, k5,
						j6, i5, l5, k6);
				l += i8;
				i1 += k7;
				k1 += j8;
				l1 += l7;
				j += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			return;
		}
		if (k >= Drawable.endY)
			return;
		if (i > Drawable.endY)
			i = Drawable.endY;
		if (j > Drawable.endY)
			j = Drawable.endY;
		if (i < j) {
			i1 = j1 <<= 16;
			l1 = i2 <<= 16;
			if (k < 0) {
				i1 -= k7 * k;
				j1 -= i8 * k;
				l1 -= l7 * k;
				i2 -= j8 * k;
				k = 0;
			}
			l <<= 16;
			k1 <<= 16;
			if (i < 0) {
				l -= i7 * i;
				k1 -= j7 * i;
				i = 0;
			}
			int k9 = k - halfParentHeight;
			l4 += j5 * k9;
			k5 += i6 * k9;
			j6 += l6 * k9;
			if (k7 < i8) {
				j -= i;
				i -= k;
				k = lineOffsets[k];
				while (--i >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, k, i1 >> 16, j1 >> 16, l1 >> 8, i2 >> 8, l4,
							k5, j6, i5, l5, k6);
					i1 += k7;
					j1 += i8;
					l1 += l7;
					i2 += j8;
					k += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				while (--j >= 0) {
					textureRasterSerial(Drawable.pixels, ai, 0, 0, k, i1 >> 16, l >> 16, l1 >> 8, k1 >> 8, l4,
							k5, j6, i5, l5, k6);
					i1 += k7;
					l += i7;
					l1 += l7;
					k1 += j7;
					k += Drawable.width;
					l4 += j5;
					k5 += i6;
					j6 += l6;
				}
				return;
			}
			j -= i;
			i -= k;
			k = lineOffsets[k];
			while (--i >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, k, j1 >> 16, i1 >> 16, i2 >> 8, l1 >> 8, l4, k5,
						j6, i5, l5, k6);
				i1 += k7;
				j1 += i8;
				l1 += l7;
				i2 += j8;
				k += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			while (--j >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, k, l >> 16, i1 >> 16, k1 >> 8, l1 >> 8, l4, k5,
						j6, i5, l5, k6);
				i1 += k7;
				l += i7;
				l1 += l7;
				k1 += j7;
				k += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			return;
		}
		l = j1 <<= 16;
		k1 = i2 <<= 16;
		if (k < 0) {
			l -= k7 * k;
			j1 -= i8 * k;
			k1 -= l7 * k;
			i2 -= j8 * k;
			k = 0;
		}
		i1 <<= 16;
		l1 <<= 16;
		if (j < 0) {
			i1 -= i7 * j;
			l1 -= j7 * j;
			j = 0;
		}
		int l9 = k - halfParentHeight;
		l4 += j5 * l9;
		k5 += i6 * l9;
		j6 += l6 * l9;
		if (k7 < i8) {
			i -= j;
			j -= k;
			k = lineOffsets[k];
			while (--j >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, k, l >> 16, j1 >> 16, k1 >> 8, i2 >> 8, l4, k5,
						j6, i5, l5, k6);
				l += k7;
				j1 += i8;
				k1 += l7;
				i2 += j8;
				k += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			while (--i >= 0) {
				textureRasterSerial(Drawable.pixels, ai, 0, 0, k, i1 >> 16, j1 >> 16, l1 >> 8, i2 >> 8, l4, k5,
						j6, i5, l5, k6);
				i1 += i7;
				j1 += i8;
				l1 += j7;
				i2 += j8;
				k += Drawable.width;
				l4 += j5;
				k5 += i6;
				j6 += l6;
			}
			return;
		}
		i -= j;
		j -= k;
		k = lineOffsets[k];
		while (--j >= 0) {
			textureRasterSerial(Drawable.pixels, ai, 0, 0, k, j1 >> 16, l >> 16, i2 >> 8, k1 >> 8, l4, k5, j6,
					i5, l5, k6);
			l += k7;
			j1 += i8;
			k1 += l7;
			i2 += j8;
			k += Drawable.width;
			l4 += j5;
			k5 += i6;
			j6 += l6;
		}
		while (--i >= 0) {
			textureRasterSerial(Drawable.pixels, ai, 0, 0, k, j1 >> 16, i1 >> 16, i2 >> 8, l1 >> 8, l4, k5, j6,
					i5, l5, k6);
			i1 += i7;
			j1 += i8;
			l1 += j7;
			i2 += j8;
			k += Drawable.width;
			l4 += j5;
			k5 += i6;
			j6 += l6;
		}
	}

	/**
	 * Converts camera-space texture gradients to steps at the current projection.
	 */
	private static int textureGradient(int coefficient, int shift) {
		if (projectionScale == CLASSIC_PROJECTION_SCALE)
			return coefficient << shift;
		return (int) (((long) coefficient << shift) * CLASSIC_PROJECTION_SCALE / projectionScale);
	}

	public static void textureRaster(int ai[], int ai1[], int i, int j, int k, int l, int i1, int j1, int k1, int l1,
									 int i2, int j2, int k2, int l2, int i3) {
		if (ParallelRasterizer.recordTexture(ai, ai1, i, j, k, l, i1, j1, k1, l1, i2, j2, k2, l2, i3))
			return;
		textureRasterSerial(ai, ai1, i, j, k, l, i1, j1, k1, l1, i2, j2, k2, l2, i3);
	}

	private static void textureRasterSerial(int ai[], int ai1[], int i, int j, int k, int l, int i1, int j1, int k1, int l1,
											int i2, int j2, int k2, int l2, int i3) {
		if (l >= i1) {
            return;
        }
		int j3;
		int k3;
		if (hClip) {
			j3 = (k1 - j1) / (i1 - l);
			if (i1 > Drawable.lastPixelX) {
                i1 = Drawable.lastPixelX;
            }
			if (l < 0) {
				j1 -= l * j3;
				l = 0;
			}
			if (l >= i1) {
                return;
            }
			k3 = i1 - l >> 3;
			j3 <<= 12;
			j1 <<= 9;
		} else {
			if (i1 - l > 7) {
				k3 = i1 - l >> 3;
				j3 = (k1 - j1) * rasterReciprocal(divTable, k3) >> 6;
			} else {
				k3 = 0;
				j3 = 0;
			}
			j1 <<= 9;
		}
		k += l;
		if (lowMemory) {
			int i4 = 0;
			int k4 = 0;
			int k6 = l - halfParentWidth;
			l1 += (k2 >> 3) * k6;
			i2 += (l2 >> 3) * k6;
			j2 += (i3 >> 3) * k6;
			int i5 = j2 >> 12;
			if (i5 != 0) {
				i = l1 / i5;
				j = i2 / i5;
				if (i < 0)
					i = 0;
				else if (i > 4032)
					i = 4032;
			}
			l1 += k2;
			i2 += l2;
			j2 += i3;
			i5 = j2 >> 12;
			if (i5 != 0) {
				i4 = l1 / i5;
				k4 = i2 / i5;
				if (i4 < 7)
					i4 = 7;
				else if (i4 > 4032)
					i4 = 4032;
			}
			int i7 = i4 - i >> 3;
			int k7 = k4 - j >> 3;
			i += (j1 & 0x600000) >> 3;
			int i8 = j1 >> 23;
			if (aBoolean1529) {
				while (k3-- > 0) {
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i = i4;
					j = k4;
					l1 += k2;
					i2 += l2;
					j2 += i3;
					int j5 = j2 >> 12;
					if (j5 != 0) {
						i4 = l1 / j5;
						k4 = i2 / j5;
						if (i4 < 7)
							i4 = 7;
						else if (i4 > 4032)
							i4 = 4032;
					}
					i7 = i4 - i >> 3;
					k7 = k4 - j >> 3;
					j1 += j3;
					i += (j1 & 0x600000) >> 3;
					i8 = j1 >> 23;
				}
				for (k3 = i1 - l & 7; k3-- > 0;) {
					ai[k++] = ai1[(j & 0xfc0) + (i >> 6)] >>> i8;
					i += i7;
					j += k7;
				}

				return;
			}
			while (k3-- > 0) {
				int k8;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i += i7;
				j += k7;
				if ((k8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = k8;
				k++;
				i = i4;
				j = k4;
				l1 += k2;
				i2 += l2;
				j2 += i3;
				int k5 = j2 >> 12;
				if (k5 != 0) {
					i4 = l1 / k5;
					k4 = i2 / k5;
					if (i4 < 7)
						i4 = 7;
					else if (i4 > 4032)
						i4 = 4032;
				}
				i7 = i4 - i >> 3;
				k7 = k4 - j >> 3;
				j1 += j3;
				i += (j1 & 0x600000) >> 3;
				i8 = j1 >> 23;
			}
			for (k3 = i1 - l & 7; k3-- > 0;) {
				int l8;
				if ((l8 = ai1[(j & 0xfc0) + (i >> 6)] >>> i8) != 0)
					ai[k] = l8;
				k++;
				i += i7;
				j += k7;
			}

			return;
		}
		int j4 = 0;
		int l4 = 0;
		int l6 = l - halfParentWidth;
		l1 += (k2 >> 3) * l6;
		i2 += (l2 >> 3) * l6;
		j2 += (i3 >> 3) * l6;
		int l5 = j2 >> 14;
		if (l5 != 0) {
			i = l1 / l5;
			j = i2 / l5;
			if (i < 0)
				i = 0;
			else if (i > 16256)
				i = 16256;
		}
		l1 += k2;
		i2 += l2;
		j2 += i3;
		l5 = j2 >> 14;
		if (l5 != 0) {
			j4 = l1 / l5;
			l4 = i2 / l5;
			if (j4 < 7)
				j4 = 7;
			else if (j4 > 16256)
				j4 = 16256;
		}
		int j7 = j4 - i >> 3;
		int l7 = l4 - j >> 3;
		i += j1 & 0x600000;
		int j8 = j1 >> 23;
		if (aBoolean1529) {
			while (k3-- > 0) {
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i = j4;
				j = l4;
				l1 += k2;
				i2 += l2;
				j2 += i3;
				int i6 = j2 >> 14;
				if (i6 != 0) {
					j4 = l1 / i6;
					l4 = i2 / i6;
					if (j4 < 7)
						j4 = 7;
					else if (j4 > 16256)
						j4 = 16256;
				}
				j7 = j4 - i >> 3;
				l7 = l4 - j >> 3;
				j1 += j3;
				i += j1 & 0x600000;
				j8 = j1 >> 23;
			}
			for (k3 = i1 - l & 7; k3-- > 0;) {
				ai[k++] = ai1[(j & 0x3f80) + (i >> 7)] >>> j8;
				i += j7;
				j += l7;
			}

			return;
		}
		while (k3-- > 0) {
			int i9;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i += j7;
			j += l7;
			if ((i9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = i9;
			k++;
			i = j4;
			j = l4;
			l1 += k2;
			i2 += l2;
			j2 += i3;
			int j6 = j2 >> 14;
			if (j6 != 0) {
				j4 = l1 / j6;
				l4 = i2 / j6;
				if (j4 < 7)
					j4 = 7;
				else if (j4 > 16256)
					j4 = 16256;
			}
			j7 = j4 - i >> 3;
			l7 = l4 - j >> 3;
			j1 += j3;
			i += j1 & 0x600000;
			j8 = j1 >> 23;
		}
		for (int l3 = i1 - l & 7; l3-- > 0;) {
			int j9;
			if ((j9 = ai1[(j & 0x3f80) + (i >> 7)] >>> j8) != 0)
				ai[k] = j9;
			k++;
			i += j7;
			j += l7;
		}

	}
}
