// Decompiled by Jad v1.5.8f. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class SceneGraph {

	/**
	 * Extra terrain and cached scenery tiles drawn beyond the original 25 tile
	 * radius in resizable mode. Zero disables the increase; negative values are treated as zero and
	 * the effective increase is capped at 27 (a 52 tile radius) for the supported
	 * 104 by 104 tile scene. Each extra tile also extends terrain visibility depth
	 * by 128 world units. Scenery picking, actors and ground items keep their original range.
	 */
	public static final int RESIZABLE_TERRAIN_DISTANCE_INCREASE = luna.ClientConfiguration.get().integer("drawDistance", 0, 27);
	private static final int CLASSIC_SCENE_RADIUS = 25;
	private static final int CLASSIC_FAR_CLIP = 3500;
	private static final int MAX_TERRAIN_RADIUS = 52;
	private static int terrainDrawRadius = CLASSIC_SCENE_RADIUS;
	private static int terrainFarClip = CLASSIC_FAR_CLIP;
	private static int resizableDrawDistanceIncrease = Math.max(0,
			Math.min(RESIZABLE_TERRAIN_DISTANCE_INCREASE, MAX_TERRAIN_RADIUS - CLASSIC_SCENE_RADIUS));
	private static int[] visibilityHeights;
	private static int visibilityWidth;
	private static int visibilityHeight;
	private static int viewportProjection = ThreeDimensionalCanvas.CLASSIC_PROJECTION_SCALE;
	private static int visibilityBelow;
	private static int visibilityAbove;
	private static boolean resizableVisibility;
	private static final Map<Integer, boolean[][][][]> extendedVisibilityCache = new LinkedHashMap<>();
	public static boolean aBoolean439;
	public int anInt440;
	public boolean aBoolean441;
	public boolean aBoolean442;
	public int anInt443;
	public static int anInt444;
	public int anInt445;
	public int anInt446;
	public boolean aBoolean447;
	public boolean aBoolean448;
	public boolean aBoolean449;
	public int anInt450;
	public static boolean lowMemory = true;
	public int anInt452;
	public int anInt453;
	public int anInt454;
	public int anIntArrayArrayArray455[][][];
	public Tile tiles[][][];
	public int anInt457;
	public int anInt458;
	public ScenegraphRelated5 aScenegraphRelated5Array459[];
	public int anIntArrayArrayArray460[][][];
	public static int anInt461;
	public static int anInt462;
	public static int anInt463;
	public static int anInt464;
	public static int anInt465;
	public static int anInt466;
	public static int anInt467;
	public static int anInt468;
	public static int anInt469;
	public static int anInt470;
	public static int anInt471;
	public static int anInt472;
	public static int anInt473;
	public static int anInt474;
	public static int anInt475;
	public static int anInt476;
	public static ScenegraphRelated5 aScenegraphRelated5Array477[] = new ScenegraphRelated5[100];
	public static final int anIntArray478[] = { 53, -53, -53, 53 };
	public static final int anIntArray479[] = { -53, -53, 53, 53 };
	public static final int anIntArray480[] = { -45, 45, 45, -45 };
	public static final int anIntArray481[] = { 45, 45, -45, -45 };
	public static boolean aBoolean482;
	public static int anInt483;
	public static int anInt484;
	public static int anInt485 = -1;
	public static int anInt486 = -1;
	public static int anInt487;
	public static int anIntArray488[];
	public static CullingCluster aClass39ArrayArray489[][];
	public static int anInt490;
	public static CullingCluster aClass39Array491[] = new CullingCluster[500];
	public static LinkedList aClass6_492 = new LinkedList();
	public static final int anIntArray493[] = { 19, 55, 38, 155, 255, 110, 137, 205, 76 };
	public static final int anIntArray494[] = { 160, 192, 80, 96, 0, 144, 80, 48, 160 };
	public static final int anIntArray495[] = { 76, 8, 137, 4, 0, 1, 38, 2, 19 };
	public static final int anIntArray496[] = { 0, 0, 2, 0, 0, 2, 1, 1, 0 };
	public static final int anIntArray497[] = { 2, 0, 0, 2, 0, 0, 0, 4, 4 };
	public static final int anIntArray498[] = { 0, 4, 4, 8, 0, 0, 8, 0, 0 };
	public static final int anIntArray499[] = { 1, 1, 0, 0, 0, 8, 0, 0, 8 };
	public static final int anIntArray500[] = { 41, 39248, 41, 4643, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 43086,
			41, 41, 41, 41, 41, 41, 41, 8602, 41, 28992, 41, 41, 41, 41, 41, 5056, 41, 41, 41, 7079, 41, 41, 41, 41,
			41, 41, 41, 41, 41, 41, 3131, 41, 41, 41 };
	public int anIntArray501[];
	public int anIntArray502[];
	public int anInt503;
	public int anIntArrayArray504[][] = { new int[16], { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 1, 0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 1, 1 }, { 1, 1, 0, 0, 1, 1, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0 },
			{ 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0, 1, 0, 0, 0, 1 }, { 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1 }, { 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 1, 0, 0 }, { 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 1, 1 },
			{ 1, 1, 1, 1, 1, 1, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0 }, { 0, 0, 0, 0, 0, 0, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1 },
			{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 1, 1, 1, 1 } };
	public int anIntArrayArray505[][] = { { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 },
			{ 12, 8, 4, 0, 13, 9, 5, 1, 14, 10, 6, 2, 15, 11, 7, 3 },
			{ 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0 },
			{ 3, 7, 11, 15, 2, 6, 10, 14, 1, 5, 9, 13, 0, 4, 8, 12 } };
	public static boolean aBooleanArrayArrayArrayArray506[][][][] = new boolean[8][32]
			[CLASSIC_SCENE_RADIUS * 2 + 1][CLASSIC_SCENE_RADIUS * 2 + 1];
	public static boolean aBooleanArrayArray507[][];
	private static boolean[][][][] objectVisibilityTables = aBooleanArrayArrayArrayArray506;
	private static boolean[][] objectVisibility;
	public static int anInt508;
	public static int anInt509;
	public static int anInt510;
	public static int anInt511;
	public static int anInt512;
	public static int anInt513;

	static {
		anInt487 = 4;
		anIntArray488 = new int[anInt487];
		aClass39ArrayArray489 = new CullingCluster[anInt487][500];
	}

	public SceneGraph(int ai[][][], int i, int j, int k, byte byte0) {
		anInt440 = -203;
		aBoolean441 = true;
		aBoolean442 = false;
		anInt445 = 2;
		anInt446 = -766;
		aBoolean447 = true;
		aBoolean448 = true;
		aBoolean449 = false;
		anInt450 = -68;
		aScenegraphRelated5Array459 = new ScenegraphRelated5[5000];
		anIntArray501 = new int[10000];
		anIntArray502 = new int[10000];
		anInt452 = j;
		anInt453 = k;
		anInt454 = i;
		tiles = new Tile[j][k][i];
		anIntArrayArrayArray460 = new int[j][k + 1][i + 1];
		anIntArrayArrayArray455 = ai;
		if (byte0 == 5)
			byte0 = 0;
		else
			anInt446 = 272;
		method241((byte) 7);
	}

	public static void method240(boolean flag) {
		aScenegraphRelated5Array477 = null;
		anIntArray488 = null;
		aClass39ArrayArray489 = null;
		aClass6_492 = null;
		aBooleanArrayArrayArrayArray506 = null;
		objectVisibilityTables = null;
		objectVisibility = null;
		visibilityHeights = null;
		resizableVisibility = false;
		extendedVisibilityCache.clear();
		if (flag) {
			return;
		} else {
			aBooleanArrayArray507 = null;
			return;
		}
	}

	public void method241(byte byte0) {
		for (int i = 0; i < anInt452; i++) {
			for (int j = 0; j < anInt453; j++) {
				for (int i1 = 0; i1 < anInt454; i1++)
					tiles[i][j][i1] = null;

			}
		}

		if (byte0 != 7) {
			for (int k = 1; k > 0; k++);
		}
		for (int l = 0; l < anInt487; l++) {
			for (int j1 = 0; j1 < anIntArray488[l]; j1++)
				aClass39ArrayArray489[l][j1] = null;

			anIntArray488[l] = 0;
		}

		for (int k1 = 0; k1 < anInt458; k1++)
			aScenegraphRelated5Array459[k1] = null;

		anInt458 = 0;
		for (int l1 = 0; l1 < aScenegraphRelated5Array477.length; l1++)
			aScenegraphRelated5Array477[l1] = null;

	}

	public void method242(int i, boolean flag) {
		if (!flag)
			aBoolean448 = !aBoolean448;
		anInt457 = i;
		for (int j = 0; j < anInt453; j++) {
			for (int k = 0; k < anInt454; k++)
				if (tiles[i][j][k] == null)
					tiles[i][j][k] = new Tile(i, j, k);

		}

	}

	public void method243(boolean flag, int i, int j) {
		Tile class50_sub3 = tiles[0][i][j];
		for (int k = 0; k < 3; k++) {
			Tile class50_sub3_1 = tiles[k][i][j] = tiles[k + 1][i][j];
			if (class50_sub3_1 != null) {
				class50_sub3_1.anInt1397--;
				for (int i1 = 0; i1 < class50_sub3_1.anInt1407; i1++) {
					ScenegraphRelated5 scenegraphRelated5 = class50_sub3_1.class5[i1];
					if ((scenegraphRelated5.anInt125 >> 29 & 3) == 2 && scenegraphRelated5.anInt119 == i && scenegraphRelated5.anInt121 == j)
						scenegraphRelated5.anInt113--;
				}

			}
		}

		if (tiles[0][i][j] == null)
			tiles[0][i][j] = new Tile(0, i, j);
		tiles[0][i][j].aClass50_Sub3_1419 = class50_sub3;
		if (!flag) {
			for (int l = 1; l > 0; l++);
		}
		tiles[3][i][j] = null;
	}

	public static void method244(int i, int j, int k, int l, int i1, int j1, int k1, int l1, int i2) {
		CullingCluster class39 = new CullingCluster();
		if (i != -8967) {
			for (int j2 = 1; j2 > 0; j2++);
		}
		class39.anInt675 = j / 128;
		class39.anInt676 = l / 128;
		class39.anInt677 = k1 / 128;
		class39.anInt678 = i1 / 128;
		class39.anInt679 = i2;
		class39.anInt680 = j;
		class39.anInt681 = l;
		class39.anInt682 = k1;
		class39.anInt683 = i1;
		class39.anInt684 = l1;
		class39.anInt685 = k;
		aClass39ArrayArray489[j1][anIntArray488[j1]++] = class39;
	}

	public void method245(int i, int j, int k, int l) {
		Tile class50_sub3 = tiles[i][j][k];
		if (class50_sub3 == null) {
			return;
		} else {
			tiles[i][j][k].anInt1411 = l;
			return;
		}
	}

	public void method246(int coord1, int coord2, int coord3, int opcode, int i1, int j1, int k1, int l1, int i2, int j2, int k2, int l2,
			int i3, int j3, int k3, int l3, int i4, int j4, int k4, int l4) {
		if (opcode == 0) {
			ScenegraphMember3 class3 = new ScenegraphMember3(k2, l2, i3, j3, -1, k4, false);
			for (int coord1i = coord1; coord1i >= 0; coord1i--)
				if (tiles[coord1i][coord2][coord3] == null)
					tiles[coord1i][coord2][coord3] = new Tile(coord1i, coord2, coord3);

			tiles[coord1][coord2][coord3].class3 = class3;
			return;
		}
		if (opcode == 1) {
			ScenegraphMember3 class3_1 = new ScenegraphMember3(k3, l3, i4, j4, j1, l4, k1 == l1 && k1 == i2 && k1 == j2);
			for (int coord1i = coord1; coord1i >= 0; coord1i--)
				if (tiles[coord1i][coord2][coord3] == null)
					tiles[coord1i][coord2][coord3] = new Tile(coord1i, coord2, coord3);

			tiles[coord1][coord2][coord3].class3 = class3_1;
			return;
		}
		ScenegraphMember20 class20 = new ScenegraphMember20(j2, k3, i2, k1, coord2, i3, j3, l4, l2, i4, 0, k2, opcode, l1, j4, j1, k4, l3, coord3, i1);
		for (int coord1i = coord1; coord1i >= 0; coord1i--)
			if (tiles[coord1i][coord2][coord3] == null)
				tiles[coord1i][coord2][coord3] = new Tile(coord1i, coord2, coord3);

		tiles[coord1][coord2][coord3].class20 = class20;
	}

	public void addSomethingToScenegraph(int coord1, int coord2, int coord3, int k, byte byte0, int l, int i1, Entity class50_sub1_sub4) {
		if (k <= 0)
			return;
		if (class50_sub1_sub4 == null)
			return;
		ScenegraphMember28 class28 = new ScenegraphMember28();
		class28.aClass50_Sub1_Sub4_570 = class50_sub1_sub4;
		class28.anInt568 = coord2 * 128 + 64;
		class28.anInt569 = coord3 * 128 + 64;
		class28.anInt567 = i1;
		class28.anInt571 = l;
		class28.aByte572 = byte0;
		if (tiles[coord1][coord2][coord3] == null)
			tiles[coord1][coord2][coord3] = new Tile(coord1, coord2, coord3);
		tiles[coord1][coord2][coord3].aClass28_1405 = class28;
	}

	public void addSomethingToScenegraph2(int coord1, int coord2, int coord3, int i, Entity class50_sub1_sub4, Entity class50_sub1_sub4_1,
										  int k, Entity class50_sub1_sub4_2, int l) {
		ScenegraphMember10 class10 = new ScenegraphMember10();
		class10.aClass50_Sub1_Sub4_176 = class50_sub1_sub4;
		class10.anInt174 = coord2 * 128 + 64;
		class10.anInt175 = coord3 * 128 + 64;
		class10.anInt173 = i;
		class10.anInt179 = k;
		class10.aClass50_Sub1_Sub4_177 = class50_sub1_sub4_1;
		class10.aClass50_Sub1_Sub4_178 = class50_sub1_sub4_2;
		if (l < 2 || l > 2)
			aBoolean447 = !aBoolean447;
		int k1 = 0;
		Tile class50_sub3 = tiles[coord1][coord2][coord3];
		if (class50_sub3 != null) {
			for (int l1 = 0; l1 < class50_sub3.anInt1407; l1++)
				if (class50_sub3.class5[l1].entity instanceof Model) {
					int i2 = ((Model) class50_sub3.class5[l1].entity).modelHeight;
					if (i2 > k1)
						k1 = i2;
				}

		}
		class10.anInt180 = k1;
		if (tiles[coord1][coord2][coord3] == null)
			tiles[coord1][coord2][coord3] = new Tile(coord1, coord2, coord3);
		tiles[coord1][coord2][coord3].aClass10_1406 = class10;
	}

	public void addSomethingToScenegraph3(int coord2, int coord3, int i, int j, int k, int l, Entity class50_sub1_sub4, int j1, byte byte0,
										  Entity class50_sub1_sub4_1, int l1) {
		if (class50_sub1_sub4_1 == null && class50_sub1_sub4 == null)
			return;
		ScenegraphMember44 class44 = new ScenegraphMember44();
		class44.uid = j1;
		class44.aByte727 = byte0;
		class44.anInt720 = coord2 * 128 + 64;
		class44.anInt721 = coord3 * 128 + 64;
		class44.anInt719 = i;
		if (j != 49878) {
			for (int i2 = 1; i2 > 0; i2++);
		}
		class44.aClass50_Sub1_Sub4_724 = class50_sub1_sub4_1;
		class44.aClass50_Sub1_Sub4_725 = class50_sub1_sub4;
		class44.anInt722 = l;
		class44.anInt723 = k;
		for (int coord1 = l1; coord1 >= 0; coord1--)
			if (tiles[coord1][coord2][coord3] == null)
				tiles[coord1][coord2][coord3] = new Tile(coord1, coord2, coord3);

		tiles[l1][coord2][coord3].aClass44_1403 = class44;
	}

	public void method250(int i, int j, int k, int l, byte byte0, int i1, int j1, int k1, int l1, int i2,
			Entity class50_sub1_sub4, int j2) {
		if (class50_sub1_sub4 == null)
			return;
		ScenegraphMember35 class35 = new ScenegraphMember35();
		class35.anInt609 = l;
		class35.aByte610 = byte0;
		class35.anInt604 = i1 * 128 + 64 + l1;
		class35.anInt605 = k1 * 128 + 64 + j1;
		if (j2 >= 0)
			anInt446 = 308;
		class35.anInt603 = i2;
		class35.aClass50_Sub1_Sub4_608 = class50_sub1_sub4;
		class35.anInt606 = j;
		class35.anInt607 = k;
		for (int k2 = i; k2 >= 0; k2--)
			if (tiles[k2][i1][k1] == null)
				tiles[k2][i1][k1] = new Tile(k2, i1, k1);

		tiles[i][i1][k1].aClass35_1404 = class35;
	}

	public boolean method251(int i, int j, int k, Entity class50_sub1_sub4, byte byte0, int l, int i1,
			int j1, int k1, int l1, int i2) {
		while (j1 >= 0)
			throw new NullPointerException();
		if (class50_sub1_sub4 == null) {
			return true;
		} else {
			int j2 = i1 * 128 + 64 * j;
			int k2 = k * 128 + 64 * k1;
			return method254(i, i1, k, j, k1, j2, k2, l1, class50_sub1_sub4, l, false, i2, byte0);
		}
	}

	public boolean method252(int i, Entity class50_sub1_sub4, int j, int k, boolean flag, int l, int i1,
			int j1, int k1, int l1) {
		if (class50_sub1_sub4 == null)
			return true;
		int i2 = j - j1;
		int j2 = k1 - j1;
		int k2 = j + j1;
		int l2 = k1 + j1;
		if (flag) {
			if (l1 > 640 && l1 < 1408)
				l2 += 128;
			if (l1 > 1152 && l1 < 1920)
				k2 += 128;
			if (l1 > 1664 || l1 < 384)
				j2 -= 128;
			if (l1 > 128 && l1 < 896)
				i2 -= 128;
		}
		i2 /= 128;
		if (l != 0)
			anInt450 = 368;
		j2 /= 128;
		k2 /= 128;
		l2 /= 128;
		return method254(i1, i2, j2, (k2 - i2) + 1, (l2 - j2) + 1, j, k1, k, class50_sub1_sub4, l1, true, i, (byte) 0);
	}

	public boolean method253(int i, int j, int k, int l, Entity class50_sub1_sub4, int i1, int j1, int k1,
			int l1, int i2, int j2, int k2, int l2) {
		if (l < 7 || l > 7)
			aBoolean449 = !aBoolean449;
		if (class50_sub1_sub4 == null)
			return true;
		else
			return method254(k2, i1, j, (j2 - i1) + 1, (k1 - j) + 1, l1, j1, i, class50_sub1_sub4, i2, true, l2,
					(byte) 0);
	}

	public boolean method254(int i, int j, int k, int l, int i1, int j1, int k1, int l1,
			Entity class50_sub1_sub4, int i2, boolean flag, int j2, byte byte0) {
		for (int k2 = j; k2 < j + l; k2++) {
			for (int l2 = k; l2 < k + i1; l2++) {
				if (k2 < 0 || l2 < 0 || k2 >= anInt453 || l2 >= anInt454)
					return false;
				Tile class50_sub3 = tiles[i][k2][l2];
				if (class50_sub3 != null && class50_sub3.anInt1407 >= 5)
					return false;
			}

		}

		ScenegraphRelated5 scenegraphRelated5 = new ScenegraphRelated5();
		scenegraphRelated5.anInt125 = j2;
		scenegraphRelated5.aByte126 = byte0;
		scenegraphRelated5.anInt113 = i;
		scenegraphRelated5.anInt115 = j1;
		scenegraphRelated5.anInt116 = k1;
		scenegraphRelated5.anInt114 = l1;
		scenegraphRelated5.entity = class50_sub1_sub4;
		scenegraphRelated5.anInt118 = i2;
		scenegraphRelated5.anInt119 = j;
		scenegraphRelated5.anInt121 = k;
		scenegraphRelated5.anInt120 = (j + l) - 1;
		scenegraphRelated5.anInt122 = (k + i1) - 1;
		for (int i3 = j; i3 < j + l; i3++) {
			for (int j3 = k; j3 < k + i1; j3++) {
				int k3 = 0;
				if (i3 > j)
					k3++;
				if (i3 < (j + l) - 1)
					k3 += 4;
				if (j3 > k)
					k3 += 8;
				if (j3 < (k + i1) - 1)
					k3 += 2;
				for (int l3 = i; l3 >= 0; l3--)
					if (tiles[l3][i3][j3] == null)
						tiles[l3][i3][j3] = new Tile(l3, i3, j3);

				Tile class50_sub3_1 = tiles[i][i3][j3];
				class50_sub3_1.class5[class50_sub3_1.anInt1407] = scenegraphRelated5;
				class50_sub3_1.anIntArray1409[class50_sub3_1.anInt1407] = k3;
				class50_sub3_1.anInt1410 |= k3;
				class50_sub3_1.anInt1407++;
			}

		}

		if (flag)
			aScenegraphRelated5Array459[anInt458++] = scenegraphRelated5;
		return true;
	}

	public void method255(int i) {
		i = 16 / i;
		for (int j = 0; j < anInt458; j++) {
			ScenegraphRelated5 scenegraphRelated5 = aScenegraphRelated5Array459[j];
			method256(scenegraphRelated5, 0);
			aScenegraphRelated5Array459[j] = null;
		}

		anInt458 = 0;
	}

	public void method256(ScenegraphRelated5 scenegraphRelated5, int i) {
		for (int j = scenegraphRelated5.anInt119; j <= scenegraphRelated5.anInt120; j++) {
			for (int k = scenegraphRelated5.anInt121; k <= scenegraphRelated5.anInt122; k++) {
				Tile class50_sub3 = tiles[scenegraphRelated5.anInt113][j][k];
				if (class50_sub3 != null) {
					for (int l = 0; l < class50_sub3.anInt1407; l++) {
						if (class50_sub3.class5[l] != scenegraphRelated5)
							continue;
						class50_sub3.anInt1407--;
						for (int i1 = l; i1 < class50_sub3.anInt1407; i1++) {
							class50_sub3.class5[i1] = class50_sub3.class5[i1 + 1];
							class50_sub3.anIntArray1409[i1] = class50_sub3.anIntArray1409[i1 + 1];
						}

						class50_sub3.class5[class50_sub3.anInt1407] = null;
						break;
					}

					class50_sub3.anInt1410 = 0;
					for (int j1 = 0; j1 < class50_sub3.anInt1407; j1++)
						class50_sub3.anInt1410 |= class50_sub3.anIntArray1409[j1];

				}
			}

		}

		if (i != 0)
			anInt443 = -317;
	}

	public void method257(int i, int j, int k, int l, int i1) {
		Tile class50_sub3 = tiles[k][l][i];
		if (class50_sub3 == null)
			return;
		ScenegraphMember35 class35 = class50_sub3.aClass35_1404;
		if (class35 == null)
			return;
		int j1 = l * 128 + 64;
		int k1 = i * 128 + 64;
		if (i1 != 0) {
			return;
		} else {
			class35.anInt604 = j1 + ((class35.anInt604 - j1) * j) / 16;
			class35.anInt605 = k1 + ((class35.anInt605 - k1) * j) / 16;
			return;
		}
	}

	public void method258(int i, int j, int k, boolean flag) {
		Tile class50_sub3 = tiles[j][k][i];
		if (class50_sub3 == null)
			return;
		class50_sub3.aClass44_1403 = null;
		if (!flag)
			anInt440 = -232;
	}

	public void method259(boolean flag, int i, int j, int k) {
		Tile class50_sub3 = tiles[k][i][j];
		if (flag)
			return;
		if (class50_sub3 == null) {
			return;
		} else {
			class50_sub3.aClass35_1404 = null;
			return;
		}
	}

	public void method260(int i, int j, int k, int l) {
		if (k >= 0)
			return;
		Tile class50_sub3 = tiles[j][l][i];
		if (class50_sub3 == null)
			return;
		for (int i1 = 0; i1 < class50_sub3.anInt1407; i1++) {
			ScenegraphRelated5 scenegraphRelated5 = class50_sub3.class5[i1];
			if ((scenegraphRelated5.anInt125 >> 29 & 3) == 2 && scenegraphRelated5.anInt119 == l && scenegraphRelated5.anInt121 == i) {
				method256(scenegraphRelated5, 0);
				return;
			}
		}

	}

	public void method261(int i, int j, boolean flag, int k) {
		Tile class50_sub3 = tiles[k][i][j];
		if (class50_sub3 == null)
			return;
		class50_sub3.aClass28_1405 = null;
		if (!flag) {
			for (int l = 1; l > 0; l++);
		}
	}

	public void method262(int i, int j, int k) {
		Tile class50_sub3 = tiles[i][j][k];
		if (class50_sub3 == null) {
			return;
		} else {
			class50_sub3.aClass10_1406 = null;
			return;
		}
	}

	public ScenegraphMember44 method263(int i, int j, int k, int l) {
		Tile class50_sub3 = tiles[i][k][l];
		if (j != 17734)
			throw new NullPointerException();
		if (class50_sub3 == null)
			return null;
		else
			return class50_sub3.aClass44_1403;
	}

	public ScenegraphMember35 method264(int i, int j, int k, boolean flag) {
		Tile class50_sub3 = tiles[i][k][j];
		if (flag)
			throw new NullPointerException();
		if (class50_sub3 == null)
			return null;
		else
			return class50_sub3.aClass35_1404;
	}

	public ScenegraphRelated5 method265(int i, byte byte0, int j, int k) {
		if (byte0 != 32) {
			for (int l = 1; l > 0; l++);
		}
		Tile class50_sub3 = tiles[k][i][j];
		if (class50_sub3 == null)
			return null;
		for (int i1 = 0; i1 < class50_sub3.anInt1407; i1++) {
			ScenegraphRelated5 scenegraphRelated5 = class50_sub3.class5[i1];
			if ((scenegraphRelated5.anInt125 >> 29 & 3) == 2 && scenegraphRelated5.anInt119 == i && scenegraphRelated5.anInt121 == j)
				return scenegraphRelated5;
		}

		return null;
	}

	public ScenegraphMember28 method266(int i, int j, int k, int l) {
		if (k != 0)
			throw new NullPointerException();
		Tile class50_sub3 = tiles[i][l][j];
		if (class50_sub3 == null || class50_sub3.aClass28_1405 == null)
			return null;
		else
			return class50_sub3.aClass28_1405;
	}

	public int method267(int i, int j, int k) {
		Tile class50_sub3 = tiles[i][j][k];
		if (class50_sub3 == null || class50_sub3.aClass44_1403 == null)
			return 0;
		else
			return class50_sub3.aClass44_1403.uid;
	}

	public int method268(int i, byte byte0, int j, int k) {
		if (byte0 != 4)
			aBoolean449 = !aBoolean449;
		Tile class50_sub3 = tiles[j][i][k];
		if (class50_sub3 == null || class50_sub3.aClass35_1404 == null)
			return 0;
		else
			return class50_sub3.aClass35_1404.anInt609;
	}

	public int method269(int i, int j, int k) {
		Tile class50_sub3 = tiles[i][j][k];
		if (class50_sub3 == null)
			return 0;
		for (int l = 0; l < class50_sub3.anInt1407; l++) {
			ScenegraphRelated5 scenegraphRelated5 = class50_sub3.class5[l];
			if ((scenegraphRelated5.anInt125 >> 29 & 3) == 2 && scenegraphRelated5.anInt119 == j && scenegraphRelated5.anInt121 == k)
				return scenegraphRelated5.anInt125;
		}

		return 0;
	}

	public int method270(int i, int j, int k) {
		Tile class50_sub3 = tiles[i][j][k];
		if (class50_sub3 == null || class50_sub3.aClass28_1405 == null)
			return 0;
		else
			return class50_sub3.aClass28_1405.anInt571;
	}

	public int method271(int plane, int x, int y, int l) {
		Tile class50_sub3 = tiles[plane][x][y];
		if (class50_sub3 == null)
			return -1;
		if (class50_sub3.aClass44_1403 != null && class50_sub3.aClass44_1403.uid == l)
			return class50_sub3.aClass44_1403.aByte727 & 0xff;
		if (class50_sub3.aClass35_1404 != null && class50_sub3.aClass35_1404.anInt609 == l)
			return class50_sub3.aClass35_1404.aByte610 & 0xff;
		if (class50_sub3.aClass28_1405 != null && class50_sub3.aClass28_1405.anInt571 == l)
			return class50_sub3.aClass28_1405.aByte572 & 0xff;
		for (int i1 = 0; i1 < class50_sub3.anInt1407; i1++)
			if (class50_sub3.class5[i1].anInt125 == l)
				return class50_sub3.class5[i1].aByte126 & 0xff;

		return -1;
	}

	public void method272(byte byte0, int i, int j, int k) {
		for (int l = 0; l < anInt452; l++) {
			for (int i1 = 0; i1 < anInt453; i1++) {
				for (int j1 = 0; j1 < anInt454; j1++) {
					Tile class50_sub3 = tiles[l][i1][j1];
					if (class50_sub3 != null) {
						ScenegraphMember44 class44 = class50_sub3.aClass44_1403;
						if (class44 != null && class44.aClass50_Sub1_Sub4_724 != null
								&& class44.aClass50_Sub1_Sub4_724.normals != null) {
							method274(j1, l, 0, 1, (Model) class44.aClass50_Sub1_Sub4_724, i1, 1);
							if (class44.aClass50_Sub1_Sub4_725 != null
									&& class44.aClass50_Sub1_Sub4_725.normals != null) {
								method274(j1, l, 0, 1, (Model) class44.aClass50_Sub1_Sub4_725, i1, 1);
								method275((Model) class44.aClass50_Sub1_Sub4_724,
										(Model) class44.aClass50_Sub1_Sub4_725, 0, 0, 0, false);
								((Model) class44.aClass50_Sub1_Sub4_725).reapplyLighting(i, j, k);
							}
							((Model) class44.aClass50_Sub1_Sub4_724).reapplyLighting(i, j, k);
						}
						for (int k1 = 0; k1 < class50_sub3.anInt1407; k1++) {
							ScenegraphRelated5 scenegraphRelated5 = class50_sub3.class5[k1];
							if (scenegraphRelated5 != null && scenegraphRelated5.entity != null
									&& scenegraphRelated5.entity.normals != null) {
								method274(j1, l, 0, (scenegraphRelated5.anInt120 - scenegraphRelated5.anInt119) + 1,
										(Model) scenegraphRelated5.entity, i1,
										(scenegraphRelated5.anInt122 - scenegraphRelated5.anInt121) + 1);
								((Model) scenegraphRelated5.entity).reapplyLighting(i, j, k);
							}
						}

						ScenegraphMember28 class28 = class50_sub3.aClass28_1405;
						if (class28 != null && class28.aClass50_Sub1_Sub4_570.normals != null) {
							method273(i1, (Model) class28.aClass50_Sub1_Sub4_570, j1, l, 0);
							((Model) class28.aClass50_Sub1_Sub4_570).reapplyLighting(i, j, k);
						}
					}
				}

			}

		}

		if (byte0 == 2)
			byte0 = 0;
	}

	public void method273(int i, Model class50_sub1_sub4_sub4, int j, int k, int l) {
		if (l != 0)
			return;
		if (i < anInt453) {
			Tile class50_sub3 = tiles[k][i + 1][j];
			if (class50_sub3 != null && class50_sub3.aClass28_1405 != null
					&& class50_sub3.aClass28_1405.aClass50_Sub1_Sub4_570.normals != null)
				method275(class50_sub1_sub4_sub4,
						(Model) class50_sub3.aClass28_1405.aClass50_Sub1_Sub4_570, 128, 0, 0, true);
		}
		if (j < anInt453) {
			Tile class50_sub3_1 = tiles[k][i][j + 1];
			if (class50_sub3_1 != null && class50_sub3_1.aClass28_1405 != null
					&& class50_sub3_1.aClass28_1405.aClass50_Sub1_Sub4_570.normals != null)
				method275(class50_sub1_sub4_sub4,
						(Model) class50_sub3_1.aClass28_1405.aClass50_Sub1_Sub4_570, 0, 0, 128, true);
		}
		if (i < anInt453 && j < anInt454) {
			Tile class50_sub3_2 = tiles[k][i + 1][j + 1];
			if (class50_sub3_2 != null && class50_sub3_2.aClass28_1405 != null
					&& class50_sub3_2.aClass28_1405.aClass50_Sub1_Sub4_570.normals != null)
				method275(class50_sub1_sub4_sub4,
						(Model) class50_sub3_2.aClass28_1405.aClass50_Sub1_Sub4_570, 128, 0, 128, true);
		}
		if (i < anInt453 && j > 0) {
			Tile class50_sub3_3 = tiles[k][i + 1][j - 1];
			if (class50_sub3_3 != null && class50_sub3_3.aClass28_1405 != null
					&& class50_sub3_3.aClass28_1405.aClass50_Sub1_Sub4_570.normals != null)
				method275(class50_sub1_sub4_sub4,
						(Model) class50_sub3_3.aClass28_1405.aClass50_Sub1_Sub4_570, 128, 0, -128,
						true);
		}
	}

	public void method274(int i, int j, int k, int l, Model class50_sub1_sub4_sub4, int i1, int j1) {
		boolean flag = true;
		int k1 = i1;
		int l1 = i1 + l;
		int i2 = i - 1;
		int j2 = i + j1;
		for (int k2 = j; k2 <= j + 1; k2++)
			if (k2 != anInt452) {
				for (int l2 = k1; l2 <= l1; l2++)
					if (l2 >= 0 && l2 < anInt453) {
						for (int i3 = i2; i3 <= j2; i3++)
							if (i3 >= 0 && i3 < anInt454 && (!flag || l2 >= l1 || i3 >= j2 || i3 < i && l2 != i1)) {
								Tile class50_sub3 = tiles[k2][l2][i3];
								if (class50_sub3 != null) {
									int j3 = (anIntArrayArrayArray455[k2][l2][i3]
											+ anIntArrayArrayArray455[k2][l2 + 1][i3]
											+ anIntArrayArrayArray455[k2][l2][i3 + 1] + anIntArrayArrayArray455[k2][l2 + 1][i3 + 1])
											/ 4
											- (anIntArrayArrayArray455[j][i1][i]
													+ anIntArrayArrayArray455[j][i1 + 1][i]
													+ anIntArrayArrayArray455[j][i1][i + 1] + anIntArrayArrayArray455[j][i1 + 1][i + 1])
											/ 4;
									ScenegraphMember44 class44 = class50_sub3.aClass44_1403;
									if (class44 != null && class44.aClass50_Sub1_Sub4_724 != null
											&& class44.aClass50_Sub1_Sub4_724.normals != null)
										method275(class50_sub1_sub4_sub4,
												(Model) class44.aClass50_Sub1_Sub4_724, (l2 - i1)
														* 128 + (1 - l) * 64, j3, (i3 - i) * 128 + (1 - j1) * 64, flag);
									if (class44 != null && class44.aClass50_Sub1_Sub4_725 != null
											&& class44.aClass50_Sub1_Sub4_725.normals != null)
										method275(class50_sub1_sub4_sub4,
												(Model) class44.aClass50_Sub1_Sub4_725, (l2 - i1)
														* 128 + (1 - l) * 64, j3, (i3 - i) * 128 + (1 - j1) * 64, flag);
									for (int k3 = 0; k3 < class50_sub3.anInt1407; k3++) {
										ScenegraphRelated5 scenegraphRelated5 = class50_sub3.class5[k3];
										if (scenegraphRelated5 != null && scenegraphRelated5.entity != null
												&& scenegraphRelated5.entity.normals != null) {
											int l3 = (scenegraphRelated5.anInt120 - scenegraphRelated5.anInt119) + 1;
											int i4 = (scenegraphRelated5.anInt122 - scenegraphRelated5.anInt121) + 1;
											method275(class50_sub1_sub4_sub4,
													(Model) scenegraphRelated5.entity,
													(scenegraphRelated5.anInt119 - i1) * 128 + (l3 - l) * 64, j3,
													(scenegraphRelated5.anInt121 - i) * 128 + (i4 - j1) * 64, flag);
										}
									}

								}
							}

					}

				k1--;
				flag = false;
			}

		if (k == 0)
			;
	}

	public void method275(Model class50_sub1_sub4_sub4,
			Model class50_sub1_sub4_sub4_1, int i, int j, int k, boolean flag) {
		anInt503++;
		int l = 0;
		int ai[] = class50_sub1_sub4_sub4_1.verticesX;
		int i1 = class50_sub1_sub4_sub4_1.verticesCount;
		int j1 = class50_sub1_sub4_sub4_1.packedXBounds >> 16;
		int k1 = (class50_sub1_sub4_sub4_1.packedXBounds << 16) >> 16;
		int l1 = class50_sub1_sub4_sub4_1.packedZBounds >> 16;
		int i2 = (class50_sub1_sub4_sub4_1.packedZBounds << 16) >> 16;
		for (int j2 = 0; j2 < class50_sub1_sub4_sub4.verticesCount; j2++) {
			VertexNormal class40 = ((Entity) (class50_sub1_sub4_sub4)).normals[j2];
			VertexNormal class40_1 = class50_sub1_sub4_sub4.vertexNormalsTable[j2];
			if (class40_1.magnitude != 0) {
				int i3 = class50_sub1_sub4_sub4.verticesY[j2] - j;
				if (i3 <= class50_sub1_sub4_sub4_1.maxBottomExtent) {
					int j3 = class50_sub1_sub4_sub4.verticesX[j2] - i;
					if (j3 >= j1 && j3 <= k1) {
						int k3 = class50_sub1_sub4_sub4.verticesZ[j2] - k;
						if (k3 >= i2 && k3 <= l1) {
							for (int l3 = 0; l3 < i1; l3++) {
								VertexNormal class40_2 = ((Entity) (class50_sub1_sub4_sub4_1)).normals[l3];
								VertexNormal class40_3 = class50_sub1_sub4_sub4_1.vertexNormalsTable[l3];
								if (j3 == ai[l3] && k3 == class50_sub1_sub4_sub4_1.verticesZ[l3]
										&& i3 == class50_sub1_sub4_sub4_1.verticesY[l3] && class40_3.magnitude != 0) {
									class40.x += class40_3.x;
									class40.y += class40_3.y;
									class40.z += class40_3.z;
									class40.magnitude += class40_3.magnitude;
									class40_2.x += class40_1.x;
									class40_2.y += class40_1.y;
									class40_2.z += class40_1.z;
									class40_2.magnitude += class40_1.magnitude;
									l++;
									anIntArray501[j2] = anInt503;
									anIntArray502[l3] = anInt503;
								}
							}

						}
					}
				}
			}
		}

		if (l < 3 || !flag)
			return;
		for (int k2 = 0; k2 < class50_sub1_sub4_sub4.faceCount; k2++)
			if (anIntArray501[class50_sub1_sub4_sub4.faceIndicesX[k2]] == anInt503
					&& anIntArray501[class50_sub1_sub4_sub4.faceIndicesY[k2]] == anInt503
					&& anIntArray501[class50_sub1_sub4_sub4.faceIndicesZ[k2]] == anInt503)
				class50_sub1_sub4_sub4.faceRenderTypes[k2] = -1;

		for (int l2 = 0; l2 < class50_sub1_sub4_sub4_1.faceCount; l2++)
			if (anIntArray502[class50_sub1_sub4_sub4_1.faceIndicesX[l2]] == anInt503
					&& anIntArray502[class50_sub1_sub4_sub4_1.faceIndicesY[l2]] == anInt503
					&& anIntArray502[class50_sub1_sub4_sub4_1.faceIndicesZ[l2]] == anInt503)
				class50_sub1_sub4_sub4_1.faceRenderTypes[l2] = -1;

	}

	public void method276(int ai[], int i, int j, int k, int l, int i1) {
		Tile class50_sub3 = tiles[k][l][i1];
		if (class50_sub3 == null)
			return;
		ScenegraphMember3 class3 = class50_sub3.class3;
		if (class3 != null) {
			int j1 = class3.anInt101;
			if (j1 == 0)
				return;
			for (int k1 = 0; k1 < 4; k1++) {
				ai[i] = j1;
				ai[i + 1] = j1;
				ai[i + 2] = j1;
				ai[i + 3] = j1;
				i += j;
			}

			return;
		}
		ScenegraphMember20 class20 = class50_sub3.class20;
		if (class20 == null)
			return;
		int l1 = class20.anInt414;
		int i2 = class20.anInt415;
		int j2 = class20.anInt416;
		int k2 = class20.anInt417;
		int ai1[] = anIntArrayArray504[l1];
		int ai2[] = anIntArrayArray505[i2];
		int l2 = 0;
		if (j2 != 0) {
			for (int i3 = 0; i3 < 4; i3++) {
				ai[i] = ai1[ai2[l2++]] != 0 ? k2 : j2;
				ai[i + 1] = ai1[ai2[l2++]] != 0 ? k2 : j2;
				ai[i + 2] = ai1[ai2[l2++]] != 0 ? k2 : j2;
				ai[i + 3] = ai1[ai2[l2++]] != 0 ? k2 : j2;
				i += j;
			}

			return;
		}
		for (int j3 = 0; j3 < 4; j3++) {
			if (ai1[ai2[l2++]] != 0)
				ai[i] = k2;
			if (ai1[ai2[l2++]] != 0)
				ai[i + 1] = k2;
			if (ai1[ai2[l2++]] != 0)
				ai[i + 2] = k2;
			if (ai1[ai2[l2++]] != 0)
				ai[i + 3] = k2;
			i += j;
		}

	}

	public static void preCalcFrustrumTable(int[] ai, int intArg0, int intArg1, int i, int j) {
		preCalcFrustrumTable(ai, intArg0, intArg1, i, j, false);
	}

	/**
	 * Builds matching terrain and cached scenery visibility for the viewport while
	 * preserving the original interaction and actor range.
	 */
	public static void preCalcFrustrumTable(int[] ai, int intArg0, int intArg1, int i, int j,
			boolean extendedTerrain) {
		preCalcFrustrumTable(ai, intArg0, intArg1, i, j, extendedTerrain, intArg1);
	}

	static void preCalcFrustrumTable(int[] heights, int width, int height, int below, int above,
			boolean resizable, int layoutHeight) {
		int projection = ThreeDimensionalCanvas.CLASSIC_PROJECTION_SCALE * height / Math.max(1, layoutHeight);
		configureVisibility(heights, width, height, below, above,
				resizable ? resizableDrawDistanceIncrease : 0, resizable, projection);
	}

	static int viewportProjectionScale() {
		return viewportProjection;
	}

	static void preCalcFrustrumTable(int[] ai, int intArg0, int intArg1, int i, int j,
			int terrainDistanceIncrease) {
		configureVisibility(ai, intArg0, intArg1, i, j, terrainDistanceIncrease, terrainDistanceIncrease != 0,
				ThreeDimensionalCanvas.CLASSIC_PROJECTION_SCALE);
	}

	/**
	 * Reuses visibility tables while the viewport and sampled heights are unchanged.
	 */
	private static void configureVisibility(int[] ai, int width, int height, int below, int above,
			int distanceIncrease, boolean resizable, int projection) {
		boolean viewportChanged = visibilityHeights == null || visibilityWidth != width
				|| visibilityHeight != height || viewportProjection != projection
				|| visibilityBelow != below || visibilityAbove != above
				|| !Arrays.equals(visibilityHeights, ai);
		if (viewportChanged) {
			visibilityHeights = ai.clone();
			visibilityWidth = width;
			visibilityHeight = height;
			viewportProjection = projection;
			visibilityBelow = below;
			visibilityAbove = above;
			objectVisibilityTables = null;
			extendedVisibilityCache.clear();
		}
		int extraTiles = Math.max(0, Math.min(distanceIncrease,
				MAX_TERRAIN_RADIUS - CLASSIC_SCENE_RADIUS));
		terrainDrawRadius = CLASSIC_SCENE_RADIUS + extraTiles;
		terrainFarClip = CLASSIC_FAR_CLIP + extraTiles * 128;
		resizableVisibility = resizable;
		anInt510 = 0;
		anInt511 = 0;
		anInt512 = width;
		anInt513 = height;
		anInt508 = width / 2;
		anInt509 = height / 2;
		if (objectVisibilityTables == null)
			objectVisibilityTables = buildVisibilityTable(ai, below, above, CLASSIC_SCENE_RADIUS, CLASSIC_FAR_CLIP);
		if (extraTiles == 0) {
			aBooleanArrayArrayArrayArray506 = objectVisibilityTables;
		} else {
			boolean[][][][] tables = extendedVisibilityCache.get(extraTiles);
			if (tables == null) {
				tables = buildVisibilityTable(ai, below, above, terrainDrawRadius, terrainFarClip);
				if (extendedVisibilityCache.size() == 2)
					extendedVisibilityCache.remove(extendedVisibilityCache.keySet().iterator().next());
				extendedVisibilityCache.put(extraTiles, tables);
			}
			aBooleanArrayArrayArrayArray506 = tables;
		}
	}

	/**
	 * Precomputes the same visibility samples for a chosen tile radius and depth.
	 */
	private static boolean[][][][] buildVisibilityTable(int[] ai, int i, int j, int radius, int farClip) {
		int visibilitySize = radius * 2 + 1;
		boolean[][][][] visibility = new boolean[8][32][visibilitySize][visibilitySize];
		boolean aflag[][][][] = new boolean[9][32][visibilitySize + 2][visibilitySize + 2];
		for (int j1 = 128; j1 <= 384; j1 += 32) {
			for (int k1 = 0; k1 < 2048; k1 += 64) {
				anInt473 = Model.sineTable[j1];
				anInt474 = Model.cosineTable[j1];
				anInt475 = Model.sineTable[k1];
				anInt476 = Model.cosineTable[k1];
				int i2 = (j1 - 128) / 32;
				int k2 = k1 / 64;
				for (int i3 = -radius - 1; i3 <= radius + 1; i3++) {
					for (int k3 = -radius - 1; k3 <= radius + 1; k3++) {
						int l3 = i3 * 128;
						int j4 = k3 * 128;
						boolean flag1 = false;
						for (int l4 = -i; l4 <= j; l4 += 128) {
							if (!method278(j4, l3, anInt444, ai[i2] + l4, farClip))
								continue;
							flag1 = true;
							break;
						}

						aflag[i2][k2][i3 + radius + 1][k3 + radius + 1] = flag1;
					}

				}

			}

		}

		for (int l1 = 0; l1 < 8; l1++) {
			for (int j2 = 0; j2 < 32; j2++) {
				for (int l2 = -radius; l2 < radius; l2++) {
					for (int j3 = -radius; j3 < radius; j3++) {
						boolean flag = false;
						label0: for (int i4 = -1; i4 <= 1; i4++) {
							for (int k4 = -1; k4 <= 1; k4++) {
								if (aflag[l1][j2][l2 + i4 + radius + 1][j3 + k4 + radius + 1])
									flag = true;
								else if (aflag[l1][(j2 + 1) % 31][l2 + i4 + radius + 1][j3 + k4 + radius + 1])
									flag = true;
								else if (aflag[l1 + 1][j2][l2 + i4 + radius + 1][j3 + k4 + radius + 1]) {
									flag = true;
								} else {
									if (!aflag[l1 + 1][(j2 + 1) % 31][l2 + i4 + radius + 1][j3 + k4 + radius + 1])
										continue;
									flag = true;
								}
								break label0;
							}

						}

						visibility[l1][j2][l2 + radius][j3 + radius] = flag;
					}

				}

			}

		}
		return visibility;
	}

	public static boolean method278(int i, int j, int k, int l) {
		return method278(i, j, k, l, terrainFarClip);
	}

	private static boolean method278(int i, int j, int k, int l, int farClip) {
		int i1 = i * anInt475 + j * anInt476 >> 16;
		int j1 = i * anInt476 - j * anInt475 >> 16;
		if (k != 0)
			aBoolean439 = !aBoolean439;
		int k1 = l * anInt473 + j1 * anInt474 >> 16;
		int l1 = l * anInt474 - j1 * anInt473 >> 16;
		if (k1 < 50 || k1 > farClip)
			return false;
		int i2 = anInt508 + i1 * viewportProjection / k1;
		int j2 = anInt509 + l1 * viewportProjection / k1;
		return i2 >= anInt510 && i2 <= anInt512 && j2 >= anInt511 && j2 <= anInt513;
	}

	public void method279(int i, int j, int k) {
		aBoolean482 = true;
		anInt483 = j;
		anInt484 = k;
		anInt485 = -1;
		if (i != 0) {
			return;
		} else {
			anInt486 = -1;
			return;
		}
	}

	public void method280(int i, int j, int k, int l, int i1, int j1, int k1) {
		if (i < 0)
			i = 0;
		else if (i >= anInt453 * 128)
			i = anInt453 * 128 - 1;
		if (i1 < 0)
			i1 = 0;
		else if (i1 >= anInt454 * 128)
			i1 = anInt454 * 128 - 1;
		anInt463++;
		anInt473 = Model.sineTable[k1];
		anInt474 = Model.cosineTable[k1];
		anInt475 = Model.sineTable[j1];
		anInt476 = Model.cosineTable[j1];
		aBooleanArrayArray507 = aBooleanArrayArrayArrayArray506[(k1 - 128) / 32][j1 / 64];
		objectVisibility = objectVisibilityTables[(k1 - 128) / 32][j1 / 64];
		anInt470 = i;
		anInt471 = l;
		anInt472 = i1;
		anInt468 = i / 128;
		anInt469 = i1 / 128;
		anInt462 = j;
		anInt464 = anInt468 - terrainDrawRadius;
		if (k != 0)
			return;
		if (anInt464 < 0)
			anInt464 = 0;
		anInt466 = anInt469 - terrainDrawRadius;
		if (anInt466 < 0)
			anInt466 = 0;
		anInt465 = anInt468 + terrainDrawRadius;
		if (anInt465 > anInt453)
			anInt465 = anInt453;
		anInt467 = anInt469 + terrainDrawRadius;
		if (anInt467 > anInt454)
			anInt467 = anInt454;
		method286(anInt445);
		anInt461 = 0;
		for (int l1 = anInt457; l1 < anInt452; l1++) {
			Tile aclass50_sub3[][] = tiles[l1];
			for (int j2 = anInt464; j2 < anInt465; j2++) {
				for (int l2 = anInt466; l2 < anInt467; l2++) {
					Tile class50_sub3 = aclass50_sub3[j2][l2];
					if (class50_sub3 != null)
						if (class50_sub3.anInt1411 > j
								|| !aBooleanArrayArray507[(j2 - anInt468) + terrainDrawRadius][(l2 - anInt469) + terrainDrawRadius]
								&& anIntArrayArrayArray455[l1][j2][l2] - l < 2000) {
							class50_sub3.aBoolean1412 = false;
							class50_sub3.aBoolean1413 = false;
							class50_sub3.anInt1415 = 0;
						} else {
							class50_sub3.aBoolean1412 = true;
							class50_sub3.aBoolean1413 = true;
							boolean classicVisible = canRenderTileObjects(l1, j2, l2);
							if (class50_sub3.anInt1407 > 0
									&& (classicVisible || hasExtendedScenery(class50_sub3)))
								class50_sub3.aBoolean1414 = true;
							else
								class50_sub3.aBoolean1414 = false;
							if (!classicVisible) {
								class50_sub3.anInt1415 = 0;
								class50_sub3.anInt1418 = 0;
							}
							anInt461++;
						}
				}

			}

		}

		for (int i2 = anInt457; i2 < anInt452; i2++) {
			Tile aclass50_sub3_1[][] = tiles[i2];
			for (int i3 = -terrainDrawRadius; i3 <= 0; i3++) {
				int j3 = anInt468 + i3;
				int l3 = anInt468 - i3;
				if (j3 >= anInt464 || l3 < anInt465) {
					for (int j4 = -terrainDrawRadius; j4 <= 0; j4++) {
						int l4 = anInt469 + j4;
						int j5 = anInt469 - j4;
						if (j3 >= anInt464) {
							if (l4 >= anInt466) {
								Tile class50_sub3_1 = aclass50_sub3_1[j3][l4];
								if (class50_sub3_1 != null && class50_sub3_1.aBoolean1412)
									method281(class50_sub3_1, true);
							}
							if (j5 < anInt467) {
								Tile class50_sub3_2 = aclass50_sub3_1[j3][j5];
								if (class50_sub3_2 != null && class50_sub3_2.aBoolean1412)
									method281(class50_sub3_2, true);
							}
						}
						if (l3 < anInt465) {
							if (l4 >= anInt466) {
								Tile class50_sub3_3 = aclass50_sub3_1[l3][l4];
								if (class50_sub3_3 != null && class50_sub3_3.aBoolean1412)
									method281(class50_sub3_3, true);
							}
							if (j5 < anInt467) {
								Tile class50_sub3_4 = aclass50_sub3_1[l3][j5];
								if (class50_sub3_4 != null && class50_sub3_4.aBoolean1412)
									method281(class50_sub3_4, true);
							}
						}
						if (anInt461 == 0) {
							aBoolean482 = false;
							return;
						}
					}

				}
			}

		}

		for (int k2 = anInt457; k2 < anInt452; k2++) {
			Tile aclass50_sub3_2[][] = tiles[k2];
			for (int k3 = -terrainDrawRadius; k3 <= 0; k3++) {
				int i4 = anInt468 + k3;
				int k4 = anInt468 - k3;
				if (i4 >= anInt464 || k4 < anInt465) {
					for (int i5 = -terrainDrawRadius; i5 <= 0; i5++) {
						int k5 = anInt469 + i5;
						int l5 = anInt469 - i5;
						if (i4 >= anInt464) {
							if (k5 >= anInt466) {
								Tile class50_sub3_5 = aclass50_sub3_2[i4][k5];
								if (class50_sub3_5 != null && class50_sub3_5.aBoolean1412)
									method281(class50_sub3_5, false);
							}
							if (l5 < anInt467) {
								Tile class50_sub3_6 = aclass50_sub3_2[i4][l5];
								if (class50_sub3_6 != null && class50_sub3_6.aBoolean1412)
									method281(class50_sub3_6, false);
							}
						}
						if (k4 < anInt465) {
							if (k5 >= anInt466) {
								Tile class50_sub3_7 = aclass50_sub3_2[k4][k5];
								if (class50_sub3_7 != null && class50_sub3_7.aBoolean1412)
									method281(class50_sub3_7, false);
							}
							if (l5 < anInt467) {
								Tile class50_sub3_8 = aclass50_sub3_2[k4][l5];
								if (class50_sub3_8 != null && class50_sub3_8.aBoolean1412)
									method281(class50_sub3_8, false);
							}
						}
						if (anInt461 == 0) {
							aBoolean482 = false;
							return;
						}
					}

				}
			}

		}

		aBoolean482 = false;
	}

	/**
	 * Identifies the original half-open tile window for interaction and actors.
	 */
	private static boolean isWithinObjectDistance(int tileX, int tileY) {
		int offsetX = tileX - anInt468;
		int offsetY = tileY - anInt469;
		return offsetX >= -CLASSIC_SCENE_RADIUS && offsetX < CLASSIC_SCENE_RADIUS
				&& offsetY >= -CLASSIC_SCENE_RADIUS && offsetY < CLASSIC_SCENE_RADIUS;
	}

	/**
	 * Retains the original visibility and height exception for interaction and actors.
	 */
	private boolean canRenderTileObjects(int plane, int tileX, int tileY) {
		return isWithinObjectDistance(tileX, tileY)
				&& (objectVisibility[tileX - anInt468 + CLASSIC_SCENE_RADIUS]
						[tileY - anInt469 + CLASSIC_SCENE_RADIUS]
						|| anIntArrayArrayArray455[plane][tileX][tileY] - anInt471 >= 2000);
	}

	/**
	 * Cache scenery uses UID type two, including non-interactive signed UIDs.
	 */
	private static boolean isCachedScenery(int uid) {
		return (uid >>> 29 & 3) == 2;
	}

	/**
	 * Admits cache scenery on the additional visible tiles without admitting actors.
	 */
	private static boolean canRenderScenery(int uid, boolean classicVisible) {
		return classicVisible || terrainDrawRadius > CLASSIC_SCENE_RADIUS && isCachedScenery(uid);
	}

	/**
	 * Keeps extended traversal active only when a tile contains cached scenery.
	 */
	private static boolean hasExtendedScenery(Tile tile) {
		if (terrainDrawRadius == CLASSIC_SCENE_RADIUS)
			return false;
		for (int index = 0; index < tile.anInt1407; index++) {
			if (isCachedScenery(tile.class5[index].anInt125))
				return true;
		}
		return false;
	}

	/**
	 * A shared multi-tile object was originally admitted by any visible footprint tile.
	 */
	private boolean isClassicObjectVisible(int plane, ScenegraphRelated5 object) {
		int minX = Math.max(object.anInt119, anInt468 - CLASSIC_SCENE_RADIUS);
		int maxX = Math.min(object.anInt120, anInt468 + CLASSIC_SCENE_RADIUS - 1);
		int minY = Math.max(object.anInt121, anInt469 - CLASSIC_SCENE_RADIUS);
		int maxY = Math.min(object.anInt122, anInt469 + CLASSIC_SCENE_RADIUS - 1);
		if (minX > maxX || minY > maxY)
			return false;
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				Tile tile = tiles[plane][x][y];
				if (tile != null && tile.anInt1411 <= anInt462 && canRenderTileObjects(plane, x, y))
					return true;
			}
		}
		return false;
	}

	/**
	 * Changes terrain and cached scenery distance together on the game thread.
	 * Fixed mode keeps its classic range until resizable mode is selected again.
	 */
	public static void setResizableDrawDistanceIncrease(int extraTiles) {
		resizableDrawDistanceIncrease = Math.max(0,
				Math.min(extraTiles, MAX_TERRAIN_RADIUS - CLASSIC_SCENE_RADIUS));
		if (visibilityHeights != null && resizableVisibility
				&& terrainDrawRadius != CLASSIC_SCENE_RADIUS + resizableDrawDistanceIncrease)
			configureVisibility(visibilityHeights, visibilityWidth, visibilityHeight, visibilityBelow,
					visibilityAbove, resizableDrawDistanceIncrease, true, viewportProjection);
	}

	/**
	 * Returns the configured shared increase used whenever resizable mode is active.
	 */
	public static int getResizableDrawDistanceIncrease() {
		return resizableDrawDistanceIncrease;
	}

	/**
	 * Retains the old scenery command API while changing both terrain and scenery distance.
	 */
	public static void setResizableSceneryDistanceIncrease(int extraTiles) {
		setResizableDrawDistanceIncrease(extraTiles);
	}

	/**
	 * Returns the shared distance through the old scenery command API.
	 */
	public static int getResizableSceneryDistanceIncrease() {
		return getResizableDrawDistanceIncrease();
	}

	/**
	 * Passes additional scenery visibility explicitly while retaining classic virtual rendering.
	 */
	private static void renderScenery(Entity entity, int yaw, int relativeX, int relativeY,
			int relativeZ, int uid, boolean classicVisible) {
		if (terrainDrawRadius > CLASSIC_SCENE_RADIUS && isCachedScenery(uid)) {
			entity.render(yaw, anInt473, anInt474, anInt475, anInt476, relativeX, relativeY,
					relativeZ, uid, terrainFarClip, classicVisible);
		} else if (classicVisible) {
			entity.render(yaw, anInt473, anInt474, anInt475, anInt476, relativeX, relativeY,
					relativeZ, uid);
		}
	}

	public void method281(Tile class50_sub3, boolean flag) {
		aClass6_492.addLast(class50_sub3);
		do {
			Tile class50_sub3_1;
			do {
				class50_sub3_1 = (Tile) aClass6_492.removeFirst();
				if (class50_sub3_1 == null)
					return;
			} while (!class50_sub3_1.aBoolean1413);
			int i = class50_sub3_1.anInt1398;
			int j = class50_sub3_1.anInt1399;
			int k = class50_sub3_1.anInt1397;
			int l = class50_sub3_1.anInt1400;
			boolean renderObjects = canRenderTileObjects(k, i, j);
			Tile aclass50_sub3[][] = tiles[k];
			if (class50_sub3_1.aBoolean1412) {
				if (flag) {
					if (k > 0) {
						Tile class50_sub3_2 = tiles[k - 1][i][j];
						if (class50_sub3_2 != null && class50_sub3_2.aBoolean1413)
							continue;
					}
					if (i <= anInt468 && i > anInt464) {
						Tile class50_sub3_3 = aclass50_sub3[i - 1][j];
						if (class50_sub3_3 != null && class50_sub3_3.aBoolean1413
								&& (class50_sub3_3.aBoolean1412 || (class50_sub3_1.anInt1410 & 1) == 0))
							continue;
					}
					if (i >= anInt468 && i < anInt465 - 1) {
						Tile class50_sub3_4 = aclass50_sub3[i + 1][j];
						if (class50_sub3_4 != null && class50_sub3_4.aBoolean1413
								&& (class50_sub3_4.aBoolean1412 || (class50_sub3_1.anInt1410 & 4) == 0))
							continue;
					}
					if (j <= anInt469 && j > anInt466) {
						Tile class50_sub3_5 = aclass50_sub3[i][j - 1];
						if (class50_sub3_5 != null && class50_sub3_5.aBoolean1413
								&& (class50_sub3_5.aBoolean1412 || (class50_sub3_1.anInt1410 & 8) == 0))
							continue;
					}
					if (j >= anInt469 && j < anInt467 - 1) {
						Tile class50_sub3_6 = aclass50_sub3[i][j + 1];
						if (class50_sub3_6 != null && class50_sub3_6.aBoolean1413
								&& (class50_sub3_6.aBoolean1412 || (class50_sub3_1.anInt1410 & 2) == 0))
							continue;
					}
				} else {
					flag = true;
				}
				class50_sub3_1.aBoolean1412 = false;
				if (class50_sub3_1.aClass50_Sub3_1419 != null) {
					Tile class50_sub3_7 = class50_sub3_1.aClass50_Sub3_1419;
					if (class50_sub3_7.class3 != null) {
						if (!method287(0, i, j))
							method282(class50_sub3_7.class3, 0, anInt473, anInt474, anInt475, anInt476, i, j);
					} else if (class50_sub3_7.class20 != null && !method287(0, i, j))
						method283(anInt474, anInt476, class50_sub3_7.class20, anInt473, j, i, anInt475, (byte) 3);
					ScenegraphMember44 class44 = class50_sub3_7.aClass44_1403;
					if (class44 != null && canRenderScenery(class44.uid, renderObjects))
						renderScenery(class44.aClass50_Sub1_Sub4_724, 0,
								class44.anInt720 - anInt470, class44.anInt719 - anInt471, class44.anInt721 - anInt472,
								class44.uid, renderObjects);
					for (int i2 = 0; i2 < class50_sub3_7.anInt1407; i2++) {
						ScenegraphRelated5 scenegraphRelated5 = class50_sub3_7.class5[i2];
						if (scenegraphRelated5 != null && canRenderScenery(scenegraphRelated5.anInt125, renderObjects))
							renderScenery(scenegraphRelated5.entity, scenegraphRelated5.anInt118,
									scenegraphRelated5.anInt115 - anInt470, scenegraphRelated5.anInt114 - anInt471,
									scenegraphRelated5.anInt116 - anInt472, scenegraphRelated5.anInt125,
									isClassicObjectVisible(k, scenegraphRelated5));
					}

				}
				boolean flag1 = false;
				if (class50_sub3_1.class3 != null) {
					if (!method287(l, i, j)) {
						flag1 = true;
						method282(class50_sub3_1.class3, l, anInt473, anInt474, anInt475, anInt476, i, j);
					}
				} else if (class50_sub3_1.class20 != null && !method287(l, i, j)) {
					flag1 = true;
					method283(anInt474, anInt476, class50_sub3_1.class20, anInt473, j, i, anInt475, (byte) 3);
				}
				int j1 = 0;
				int j2 = 0;
				ScenegraphMember44 class44_3 = class50_sub3_1.aClass44_1403;
				if (class44_3 != null && !canRenderScenery(class44_3.uid, renderObjects))
					class44_3 = null;
				ScenegraphMember35 class35_1 = class50_sub3_1.aClass35_1404;
				if (class35_1 != null && !canRenderScenery(class35_1.anInt609, renderObjects))
					class35_1 = null;
				if (class44_3 != null || class35_1 != null) {
					if (anInt468 == i)
						j1++;
					else if (anInt468 < i)
						j1 += 2;
					if (anInt469 == j)
						j1 += 3;
					else if (anInt469 > j)
						j1 += 6;
					j2 = anIntArray493[j1];
					class50_sub3_1.anInt1418 = anIntArray495[j1];
				}
				if (class44_3 != null) {
					if ((class44_3.anInt722 & anIntArray494[j1]) != 0) {
						if (class44_3.anInt722 == 16) {
							class50_sub3_1.anInt1415 = 3;
							class50_sub3_1.anInt1416 = anIntArray496[j1];
							class50_sub3_1.anInt1417 = 3 - class50_sub3_1.anInt1416;
						} else if (class44_3.anInt722 == 32) {
							class50_sub3_1.anInt1415 = 6;
							class50_sub3_1.anInt1416 = anIntArray497[j1];
							class50_sub3_1.anInt1417 = 6 - class50_sub3_1.anInt1416;
						} else if (class44_3.anInt722 == 64) {
							class50_sub3_1.anInt1415 = 12;
							class50_sub3_1.anInt1416 = anIntArray498[j1];
							class50_sub3_1.anInt1417 = 12 - class50_sub3_1.anInt1416;
						} else {
							class50_sub3_1.anInt1415 = 9;
							class50_sub3_1.anInt1416 = anIntArray499[j1];
							class50_sub3_1.anInt1417 = 9 - class50_sub3_1.anInt1416;
						}
					} else {
						class50_sub3_1.anInt1415 = 0;
					}
					if ((class44_3.anInt722 & j2) != 0 && !method288(l, i, j, class44_3.anInt722))
						renderScenery(class44_3.aClass50_Sub1_Sub4_724, 0,
								class44_3.anInt720 - anInt470, class44_3.anInt719 - anInt471, class44_3.anInt721
										- anInt472, class44_3.uid, renderObjects);
					if ((class44_3.anInt723 & j2) != 0 && !method288(l, i, j, class44_3.anInt723))
						renderScenery(class44_3.aClass50_Sub1_Sub4_725, 0,
								class44_3.anInt720 - anInt470, class44_3.anInt719 - anInt471, class44_3.anInt721
										- anInt472, class44_3.uid, renderObjects);
				}
				if (class35_1 != null && !method289(l, i, j, class35_1.aClass50_Sub1_Sub4_608.height))
					if ((class35_1.anInt606 & j2) != 0)
						renderScenery(class35_1.aClass50_Sub1_Sub4_608, class35_1.anInt607,
								class35_1.anInt604 - anInt470, class35_1.anInt603 - anInt471,
								class35_1.anInt605 - anInt472, class35_1.anInt609, renderObjects);
					else if ((class35_1.anInt606 & 0x300) != 0) {
						int j4 = class35_1.anInt604 - anInt470;
						int l5 = class35_1.anInt603 - anInt471;
						int k6 = class35_1.anInt605 - anInt472;
						int i8 = class35_1.anInt607;
						int k9;
						if (i8 == 1 || i8 == 2)
							k9 = -j4;
						else
							k9 = j4;
						int k10;
						if (i8 == 2 || i8 == 3)
							k10 = -k6;
						else
							k10 = k6;
						if ((class35_1.anInt606 & 0x100) != 0 && k10 < k9) {
							int i11 = j4 + anIntArray478[i8];
							int k11 = k6 + anIntArray479[i8];
							renderScenery(class35_1.aClass50_Sub1_Sub4_608, i8 * 512 + 256,
									i11, l5, k11, class35_1.anInt609, renderObjects);
						}
						if ((class35_1.anInt606 & 0x200) != 0 && k10 > k9) {
							int j11 = j4 + anIntArray480[i8];
							int l11 = k6 + anIntArray481[i8];
							renderScenery(class35_1.aClass50_Sub1_Sub4_608, i8 * 512 + 1280 & 0x7ff,
									j11, l5, l11, class35_1.anInt609, renderObjects);
						}
					}
				if (flag1) {
					ScenegraphMember28 class28 = class50_sub3_1.aClass28_1405;
					if (class28 != null && canRenderScenery(class28.anInt571, renderObjects))
						renderScenery(class28.aClass50_Sub1_Sub4_570, 0,
								class28.anInt568 - anInt470, class28.anInt567 - anInt471, class28.anInt569 - anInt472,
								class28.anInt571, renderObjects);
					ScenegraphMember10 class10_1 = renderObjects ? class50_sub3_1.aClass10_1406 : null;
					if (class10_1 != null && class10_1.anInt180 == 0) {
						if (class10_1.aClass50_Sub1_Sub4_177 != null)
							class10_1.aClass50_Sub1_Sub4_177.render(0, anInt473, anInt474, anInt475, anInt476,
									class10_1.anInt174 - anInt470, class10_1.anInt173 - anInt471, class10_1.anInt175
											- anInt472, class10_1.anInt179);
						if (class10_1.aClass50_Sub1_Sub4_178 != null)
							class10_1.aClass50_Sub1_Sub4_178.render(0, anInt473, anInt474, anInt475, anInt476,
									class10_1.anInt174 - anInt470, class10_1.anInt173 - anInt471, class10_1.anInt175
											- anInt472, class10_1.anInt179);
						if (class10_1.aClass50_Sub1_Sub4_176 != null)
							class10_1.aClass50_Sub1_Sub4_176.render(0, anInt473, anInt474, anInt475, anInt476,
									class10_1.anInt174 - anInt470, class10_1.anInt173 - anInt471, class10_1.anInt175
											- anInt472, class10_1.anInt179);
					}
				}
				int k4 = class50_sub3_1.anInt1410;
				if (k4 != 0) {
					if (i < anInt468 && (k4 & 4) != 0) {
						Tile class50_sub3_17 = aclass50_sub3[i + 1][j];
						if (class50_sub3_17 != null && class50_sub3_17.aBoolean1413)
							aClass6_492.addLast(class50_sub3_17);
					}
					if (j < anInt469 && (k4 & 2) != 0) {
						Tile class50_sub3_18 = aclass50_sub3[i][j + 1];
						if (class50_sub3_18 != null && class50_sub3_18.aBoolean1413)
							aClass6_492.addLast(class50_sub3_18);
					}
					if (i > anInt468 && (k4 & 1) != 0) {
						Tile class50_sub3_19 = aclass50_sub3[i - 1][j];
						if (class50_sub3_19 != null && class50_sub3_19.aBoolean1413)
							aClass6_492.addLast(class50_sub3_19);
					}
					if (j > anInt469 && (k4 & 8) != 0) {
						Tile class50_sub3_20 = aclass50_sub3[i][j - 1];
						if (class50_sub3_20 != null && class50_sub3_20.aBoolean1413)
							aClass6_492.addLast(class50_sub3_20);
					}
				}
			}
			if (class50_sub3_1.anInt1415 != 0) {
				boolean flag2 = true;
				for (int k1 = 0; k1 < class50_sub3_1.anInt1407; k1++) {
					if (!canRenderScenery(class50_sub3_1.class5[k1].anInt125, renderObjects)
							|| class50_sub3_1.class5[k1].anInt124 == anInt463
							|| (class50_sub3_1.anIntArray1409[k1] & class50_sub3_1.anInt1415) != class50_sub3_1.anInt1416)
						continue;
					flag2 = false;
					break;
				}

				if (flag2) {
					ScenegraphMember44 class44_1 = class50_sub3_1.aClass44_1403;
					if (!method288(l, i, j, class44_1.anInt722))
						renderScenery(class44_1.aClass50_Sub1_Sub4_724, 0,
								class44_1.anInt720 - anInt470, class44_1.anInt719 - anInt471, class44_1.anInt721
										- anInt472, class44_1.uid, renderObjects);
					class50_sub3_1.anInt1415 = 0;
				}
			}
			if (class50_sub3_1.aBoolean1414)
				try {
					int i1 = class50_sub3_1.anInt1407;
					class50_sub3_1.aBoolean1414 = false;
					int l1 = 0;
					label0: for (int k2 = 0; k2 < i1; k2++) {
						ScenegraphRelated5 scenegraphRelated5_1 = class50_sub3_1.class5[k2];
						if (!canRenderScenery(scenegraphRelated5_1.anInt125, renderObjects)
								|| scenegraphRelated5_1.anInt124 == anInt463)
							continue;
						for (int k3 = scenegraphRelated5_1.anInt119; k3 <= scenegraphRelated5_1.anInt120; k3++) {
							for (int l4 = scenegraphRelated5_1.anInt121; l4 <= scenegraphRelated5_1.anInt122; l4++) {
								Tile class50_sub3_21 = aclass50_sub3[k3][l4];
								if (class50_sub3_21.aBoolean1412) {
									class50_sub3_1.aBoolean1414 = true;
								} else {
									if (class50_sub3_21.anInt1415 == 0)
										continue;
									int l6 = 0;
									if (k3 > scenegraphRelated5_1.anInt119)
										l6++;
									if (k3 < scenegraphRelated5_1.anInt120)
										l6 += 4;
									if (l4 > scenegraphRelated5_1.anInt121)
										l6 += 8;
									if (l4 < scenegraphRelated5_1.anInt122)
										l6 += 2;
									if ((l6 & class50_sub3_21.anInt1415) != class50_sub3_1.anInt1417)
										continue;
									class50_sub3_1.aBoolean1414 = true;
								}
								continue label0;
							}

						}

						aScenegraphRelated5Array477[l1++] = scenegraphRelated5_1;
						int i5 = anInt468 - scenegraphRelated5_1.anInt119;
						int i6 = scenegraphRelated5_1.anInt120 - anInt468;
						if (i6 > i5)
							i5 = i6;
						int i7 = anInt469 - scenegraphRelated5_1.anInt121;
						int j8 = scenegraphRelated5_1.anInt122 - anInt469;
						if (j8 > i7)
							scenegraphRelated5_1.anInt123 = i5 + j8;
						else
							scenegraphRelated5_1.anInt123 = i5 + i7;
					}

					while (l1 > 0) {
						int i3 = -50;
						int l3 = -1;
						for (int j5 = 0; j5 < l1; j5++) {
							ScenegraphRelated5 scenegraphRelated5_2 = aScenegraphRelated5Array477[j5];
							if (scenegraphRelated5_2.anInt124 != anInt463)
								if (scenegraphRelated5_2.anInt123 > i3) {
									i3 = scenegraphRelated5_2.anInt123;
									l3 = j5;
								} else if (scenegraphRelated5_2.anInt123 == i3) {
									int j7 = scenegraphRelated5_2.anInt115 - anInt470;
									int k8 = scenegraphRelated5_2.anInt116 - anInt472;
									int l9 = aScenegraphRelated5Array477[l3].anInt115 - anInt470;
									int l10 = aScenegraphRelated5Array477[l3].anInt116 - anInt472;
									if (j7 * j7 + k8 * k8 > l9 * l9 + l10 * l10)
										l3 = j5;
								}
						}

						if (l3 == -1)
							break;
						ScenegraphRelated5 scenegraphRelated5_3 = aScenegraphRelated5Array477[l3];
						scenegraphRelated5_3.anInt124 = anInt463;
						if (!method290(l, scenegraphRelated5_3.anInt119, scenegraphRelated5_3.anInt120, scenegraphRelated5_3.anInt121, scenegraphRelated5_3.anInt122,
								scenegraphRelated5_3.entity.height))
							renderScenery(scenegraphRelated5_3.entity, scenegraphRelated5_3.anInt118,
									scenegraphRelated5_3.anInt115 - anInt470, scenegraphRelated5_3.anInt114 - anInt471,
									scenegraphRelated5_3.anInt116 - anInt472, scenegraphRelated5_3.anInt125,
									isClassicObjectVisible(k, scenegraphRelated5_3));
						for (int k7 = scenegraphRelated5_3.anInt119; k7 <= scenegraphRelated5_3.anInt120; k7++) {
							for (int l8 = scenegraphRelated5_3.anInt121; l8 <= scenegraphRelated5_3.anInt122; l8++) {
								Tile class50_sub3_22 = aclass50_sub3[k7][l8];
								if (class50_sub3_22.anInt1415 != 0)
									aClass6_492.addLast(class50_sub3_22);
								else if ((k7 != i || l8 != j) && class50_sub3_22.aBoolean1413)
									aClass6_492.addLast(class50_sub3_22);
							}

						}

					}
					if (class50_sub3_1.aBoolean1414)
						continue;
				} catch (Exception _ex) {
					class50_sub3_1.aBoolean1414 = false;
				}
			if (!class50_sub3_1.aBoolean1413 || class50_sub3_1.anInt1415 != 0)
				continue;
			if (i <= anInt468 && i > anInt464) {
				Tile class50_sub3_8 = aclass50_sub3[i - 1][j];
				if (class50_sub3_8 != null && class50_sub3_8.aBoolean1413)
					continue;
			}
			if (i >= anInt468 && i < anInt465 - 1) {
				Tile class50_sub3_9 = aclass50_sub3[i + 1][j];
				if (class50_sub3_9 != null && class50_sub3_9.aBoolean1413)
					continue;
			}
			if (j <= anInt469 && j > anInt466) {
				Tile class50_sub3_10 = aclass50_sub3[i][j - 1];
				if (class50_sub3_10 != null && class50_sub3_10.aBoolean1413)
					continue;
			}
			if (j >= anInt469 && j < anInt467 - 1) {
				Tile class50_sub3_11 = aclass50_sub3[i][j + 1];
				if (class50_sub3_11 != null && class50_sub3_11.aBoolean1413)
					continue;
			}
			class50_sub3_1.aBoolean1413 = false;
			anInt461--;
			ScenegraphMember10 class10 = renderObjects ? class50_sub3_1.aClass10_1406 : null;
			if (class10 != null && class10.anInt180 != 0) {
				if (class10.aClass50_Sub1_Sub4_177 != null)
					class10.aClass50_Sub1_Sub4_177.render(0, anInt473, anInt474, anInt475, anInt476,
							class10.anInt174 - anInt470, class10.anInt173 - anInt471 - class10.anInt180,
							class10.anInt175 - anInt472, class10.anInt179);
				if (class10.aClass50_Sub1_Sub4_178 != null)
					class10.aClass50_Sub1_Sub4_178.render(0, anInt473, anInt474, anInt475, anInt476,
							class10.anInt174 - anInt470, class10.anInt173 - anInt471 - class10.anInt180,
							class10.anInt175 - anInt472, class10.anInt179);
				if (class10.aClass50_Sub1_Sub4_176 != null)
					class10.aClass50_Sub1_Sub4_176.render(0, anInt473, anInt474, anInt475, anInt476,
							class10.anInt174 - anInt470, class10.anInt173 - anInt471 - class10.anInt180,
							class10.anInt175 - anInt472, class10.anInt179);
			}
			if (class50_sub3_1.anInt1418 != 0) {
				ScenegraphMember35 class35 = class50_sub3_1.aClass35_1404;
				if (class35 != null && canRenderScenery(class35.anInt609, renderObjects)
						&& !method289(l, i, j, class35.aClass50_Sub1_Sub4_608.height))
					if ((class35.anInt606 & class50_sub3_1.anInt1418) != 0)
						renderScenery(class35.aClass50_Sub1_Sub4_608, class35.anInt607,
								class35.anInt604 - anInt470, class35.anInt603 - anInt471, class35.anInt605
										- anInt472, class35.anInt609, renderObjects);
					else if ((class35.anInt606 & 0x300) != 0) {
						int l2 = class35.anInt604 - anInt470;
						int j3 = class35.anInt603 - anInt471;
						int i4 = class35.anInt605 - anInt472;
						int k5 = class35.anInt607;
						int j6;
						if (k5 == 1 || k5 == 2)
							j6 = -l2;
						else
							j6 = l2;
						int l7;
						if (k5 == 2 || k5 == 3)
							l7 = -i4;
						else
							l7 = i4;
						if ((class35.anInt606 & 0x100) != 0 && l7 >= j6) {
							int i9 = l2 + anIntArray478[k5];
							int i10 = i4 + anIntArray479[k5];
							renderScenery(class35.aClass50_Sub1_Sub4_608, k5 * 512 + 256,
									i9, j3, i10, class35.anInt609, renderObjects);
						}
						if ((class35.anInt606 & 0x200) != 0 && l7 <= j6) {
							int j9 = l2 + anIntArray480[k5];
							int j10 = i4 + anIntArray481[k5];
							renderScenery(class35.aClass50_Sub1_Sub4_608, k5 * 512 + 1280 & 0x7ff,
									j9, j3, j10, class35.anInt609, renderObjects);
						}
					}
				ScenegraphMember44 class44_2 = class50_sub3_1.aClass44_1403;
				if (class44_2 != null && canRenderScenery(class44_2.uid, renderObjects)) {
					if ((class44_2.anInt723 & class50_sub3_1.anInt1418) != 0 && !method288(l, i, j, class44_2.anInt723))
						renderScenery(class44_2.aClass50_Sub1_Sub4_725, 0,
								class44_2.anInt720 - anInt470, class44_2.anInt719 - anInt471, class44_2.anInt721
										- anInt472, class44_2.uid, renderObjects);
					if ((class44_2.anInt722 & class50_sub3_1.anInt1418) != 0 && !method288(l, i, j, class44_2.anInt722))
						renderScenery(class44_2.aClass50_Sub1_Sub4_724, 0,
								class44_2.anInt720 - anInt470, class44_2.anInt719 - anInt471, class44_2.anInt721
										- anInt472, class44_2.uid, renderObjects);
				}
			}
			if (k < anInt452 - 1) {
				Tile class50_sub3_12 = tiles[k + 1][i][j];
				if (class50_sub3_12 != null && class50_sub3_12.aBoolean1413)
					aClass6_492.addLast(class50_sub3_12);
			}
			if (i < anInt468) {
				Tile class50_sub3_13 = aclass50_sub3[i + 1][j];
				if (class50_sub3_13 != null && class50_sub3_13.aBoolean1413)
					aClass6_492.addLast(class50_sub3_13);
			}
			if (j < anInt469) {
				Tile class50_sub3_14 = aclass50_sub3[i][j + 1];
				if (class50_sub3_14 != null && class50_sub3_14.aBoolean1413)
					aClass6_492.addLast(class50_sub3_14);
			}
			if (i > anInt468) {
				Tile class50_sub3_15 = aclass50_sub3[i - 1][j];
				if (class50_sub3_15 != null && class50_sub3_15.aBoolean1413)
					aClass6_492.addLast(class50_sub3_15);
			}
			if (j > anInt469) {
				Tile class50_sub3_16 = aclass50_sub3[i][j - 1];
				if (class50_sub3_16 != null && class50_sub3_16.aBoolean1413)
					aClass6_492.addLast(class50_sub3_16);
			}
		} while (true);
	}

	public void method282(ScenegraphMember3 class3, int i, int j, int k, int l, int i1, int j1, int k1) {
		int l1;
		int i2 = l1 = (j1 << 7) - anInt470;
		int j2;
		int k2 = j2 = (k1 << 7) - anInt472;
		int l2;
		int i3 = l2 = i2 + 128;
		int j3;
		int k3 = j3 = k2 + 128;
		int l3 = anIntArrayArrayArray455[i][j1][k1] - anInt471;
		int i4 = anIntArrayArrayArray455[i][j1 + 1][k1] - anInt471;
		int j4 = anIntArrayArrayArray455[i][j1 + 1][k1 + 1] - anInt471;
		int k4 = anIntArrayArrayArray455[i][j1][k1 + 1] - anInt471;
		int l4 = k2 * l + i2 * i1 >> 16;
		k2 = k2 * i1 - i2 * l >> 16;
		i2 = l4;
		l4 = l3 * k - k2 * j >> 16;
		k2 = l3 * j + k2 * k >> 16;
		l3 = l4;
		if (k2 < 50)
			return;
		l4 = j2 * l + i3 * i1 >> 16;
		j2 = j2 * i1 - i3 * l >> 16;
		i3 = l4;
		l4 = i4 * k - j2 * j >> 16;
		j2 = i4 * j + j2 * k >> 16;
		i4 = l4;
		if (j2 < 50)
			return;
		l4 = k3 * l + l2 * i1 >> 16;
		k3 = k3 * i1 - l2 * l >> 16;
		l2 = l4;
		l4 = j4 * k - k3 * j >> 16;
		k3 = j4 * j + k3 * k >> 16;
		j4 = l4;
		if (k3 < 50)
			return;
		l4 = j3 * l + l1 * i1 >> 16;
		j3 = j3 * i1 - l1 * l >> 16;
		l1 = l4;
		l4 = k4 * k - j3 * j >> 16;
		j3 = k4 * j + j3 * k >> 16;
		k4 = l4;
		if (j3 < 50)
			return;
		int i5 = ThreeDimensionalCanvas.halfParentWidth + i2 * ThreeDimensionalCanvas.projectionScale / k2;
		int j5 = ThreeDimensionalCanvas.halfParentHeight + l3 * ThreeDimensionalCanvas.projectionScale / k2;
		int k5 = ThreeDimensionalCanvas.halfParentWidth + i3 * ThreeDimensionalCanvas.projectionScale / j2;
		int l5 = ThreeDimensionalCanvas.halfParentHeight + i4 * ThreeDimensionalCanvas.projectionScale / j2;
		int i6 = ThreeDimensionalCanvas.halfParentWidth + l2 * ThreeDimensionalCanvas.projectionScale / k3;
		int j6 = ThreeDimensionalCanvas.halfParentHeight + j4 * ThreeDimensionalCanvas.projectionScale / k3;
		int k6 = ThreeDimensionalCanvas.halfParentWidth + l1 * ThreeDimensionalCanvas.projectionScale / j3;
		int l6 = ThreeDimensionalCanvas.halfParentHeight + k4 * ThreeDimensionalCanvas.projectionScale / j3;
		ThreeDimensionalCanvas.anInt1531 = 0;
		if ((i6 - k6) * (l5 - l6) - (j6 - l6) * (k5 - k6) > 0) {
			ThreeDimensionalCanvas.hClip = false;
			if (i6 < 0 || k6 < 0 || k5 < 0 || i6 > Drawable.lastPixelX || k6 > Drawable.lastPixelX
					|| k5 > Drawable.lastPixelX)
				ThreeDimensionalCanvas.hClip = true;
			if (aBoolean482 && method285(anInt483, anInt484, j6, l6, l5, i6, k6, k5)) {
				anInt485 = j1;
				anInt486 = k1;
			}
			if (class3.anInt99 == -1) {
				if (class3.anInt97 != 0xbc614e)
					ThreeDimensionalCanvas.gouraudTriangle(j6, l6, l5, i6, k6, k5, class3.anInt97, class3.anInt98,
							class3.anInt96);
			} else if (!lowMemory) {
				if (class3.aBoolean100)
					ThreeDimensionalCanvas.textureTriangle(j6, l6, l5, i6, k6, k5, class3.anInt97, class3.anInt98,
							class3.anInt96, i2, i3, l1, l3, i4, k4, k2, j2, j3, class3.anInt99);
				else
					ThreeDimensionalCanvas.textureTriangle(j6, l6, l5, i6, k6, k5, class3.anInt97, class3.anInt98,
							class3.anInt96, l2, l1, i3, j4, k4, i4, k3, j3, j2, class3.anInt99);
			} else {
				int i7 = anIntArray500[class3.anInt99];
				ThreeDimensionalCanvas.gouraudTriangle(j6, l6, l5, i6, k6, k5, method284(class3.anInt97, i7, 0), method284(
						class3.anInt98, i7, 0), method284(class3.anInt96, i7, 0));
			}
		}
		if ((i5 - k5) * (l6 - l5) - (j5 - l5) * (k6 - k5) > 0) {
			ThreeDimensionalCanvas.hClip = false;
			if (i5 < 0 || k5 < 0 || k6 < 0 || i5 > Drawable.lastPixelX || k5 > Drawable.lastPixelX
					|| k6 > Drawable.lastPixelX)
				ThreeDimensionalCanvas.hClip = true;
			if (aBoolean482 && method285(anInt483, anInt484, j5, l5, l6, i5, k5, k6)) {
				anInt485 = j1;
				anInt486 = k1;
			}
			if (class3.anInt99 == -1) {
				if (class3.anInt95 != 0xbc614e) {
					ThreeDimensionalCanvas.gouraudTriangle(j5, l5, l6, i5, k5, k6, class3.anInt95, class3.anInt96,
							class3.anInt98);
					return;
				}
			} else {
				if (!lowMemory) {
					ThreeDimensionalCanvas.textureTriangle(j5, l5, l6, i5, k5, k6, class3.anInt95, class3.anInt96,
							class3.anInt98, i2, i3, l1, l3, i4, k4, k2, j2, j3, class3.anInt99);
					return;
				}
				int j7 = anIntArray500[class3.anInt99];
				ThreeDimensionalCanvas.gouraudTriangle(j5, l5, l6, i5, k5, k6, method284(class3.anInt95, j7, 0), method284(
						class3.anInt96, j7, 0), method284(class3.anInt98, j7, 0));
			}
		}
	}

	public void method283(int i, int j, ScenegraphMember20 class20, int k, int l, int i1, int j1, byte byte0) {
		int k1 = class20.anIntArray403.length;
		for (int l1 = 0; l1 < k1; l1++) {
			int i2 = class20.anIntArray403[l1] - anInt470;
			int k2 = class20.anIntArray404[l1] - anInt471;
			int i3 = class20.anIntArray405[l1] - anInt472;
			int k3 = i3 * j1 + i2 * j >> 16;
			i3 = i3 * j - i2 * j1 >> 16;
			i2 = k3;
			k3 = k2 * i - i3 * k >> 16;
			i3 = k2 * k + i3 * i >> 16;
			k2 = k3;
			if (i3 < 50)
				return;
			if (class20.anIntArray412 != null) {
				ScenegraphMember20.anIntArray420[l1] = i2;
				ScenegraphMember20.anIntArray421[l1] = k2;
				ScenegraphMember20.anIntArray422[l1] = i3;
			}
			ScenegraphMember20.anIntArray418[l1] = ThreeDimensionalCanvas.halfParentWidth + i2 * ThreeDimensionalCanvas.projectionScale / i3;
			ScenegraphMember20.anIntArray419[l1] = ThreeDimensionalCanvas.halfParentHeight + k2 * ThreeDimensionalCanvas.projectionScale / i3;
		}

		ThreeDimensionalCanvas.anInt1531 = 0;
		k1 = class20.anIntArray409.length;
		if (byte0 != 3)
			return;
		for (int j2 = 0; j2 < k1; j2++) {
			int l2 = class20.anIntArray409[j2];
			int j3 = class20.anIntArray410[j2];
			int l3 = class20.anIntArray411[j2];
			int i4 = ScenegraphMember20.anIntArray418[l2];
			int j4 = ScenegraphMember20.anIntArray418[j3];
			int k4 = ScenegraphMember20.anIntArray418[l3];
			int l4 = ScenegraphMember20.anIntArray419[l2];
			int i5 = ScenegraphMember20.anIntArray419[j3];
			int j5 = ScenegraphMember20.anIntArray419[l3];
			if ((i4 - j4) * (j5 - i5) - (l4 - i5) * (k4 - j4) > 0) {
				ThreeDimensionalCanvas.hClip = false;
				if (i4 < 0 || j4 < 0 || k4 < 0 || i4 > Drawable.lastPixelX || j4 > Drawable.lastPixelX
						|| k4 > Drawable.lastPixelX)
					ThreeDimensionalCanvas.hClip = true;
				if (aBoolean482 && method285(anInt483, anInt484, l4, i5, j5, i4, j4, k4)) {
					anInt485 = i1;
					anInt486 = l;
				}
				if (class20.anIntArray412 == null || class20.anIntArray412[j2] == -1) {
					if (class20.anIntArray406[j2] != 0xbc614e)
						ThreeDimensionalCanvas.gouraudTriangle(l4, i5, j5, i4, j4, k4, class20.anIntArray406[j2],
								class20.anIntArray407[j2], class20.anIntArray408[j2]);
				} else if (!lowMemory) {
					if (class20.aBoolean413)
						ThreeDimensionalCanvas.textureTriangle(l4, i5, j5, i4, j4, k4, class20.anIntArray406[j2],
								class20.anIntArray407[j2], class20.anIntArray408[j2], ScenegraphMember20.anIntArray420[0],
								ScenegraphMember20.anIntArray420[1], ScenegraphMember20.anIntArray420[3], ScenegraphMember20.anIntArray421[0],
								ScenegraphMember20.anIntArray421[1], ScenegraphMember20.anIntArray421[3], ScenegraphMember20.anIntArray422[0],
								ScenegraphMember20.anIntArray422[1], ScenegraphMember20.anIntArray422[3], class20.anIntArray412[j2]);
					else
						ThreeDimensionalCanvas.textureTriangle(l4, i5, j5, i4, j4, k4, class20.anIntArray406[j2],
								class20.anIntArray407[j2], class20.anIntArray408[j2], ScenegraphMember20.anIntArray420[l2],
								ScenegraphMember20.anIntArray420[j3], ScenegraphMember20.anIntArray420[l3], ScenegraphMember20.anIntArray421[l2],
								ScenegraphMember20.anIntArray421[j3], ScenegraphMember20.anIntArray421[l3], ScenegraphMember20.anIntArray422[l2],
								ScenegraphMember20.anIntArray422[j3], ScenegraphMember20.anIntArray422[l3], class20.anIntArray412[j2]);
				} else {
					int k5 = anIntArray500[class20.anIntArray412[j2]];
					ThreeDimensionalCanvas.gouraudTriangle(l4, i5, j5, i4, j4, k4,
							method284(class20.anIntArray406[j2], k5, 0), method284(class20.anIntArray407[j2], k5, 0),
							method284(class20.anIntArray408[j2], k5, 0));
				}
			}
		}

	}

	public int method284(int i, int j, int k) {
		i = 127 - i;
		if (k != 0)
			return anInt443;
		i = (i * (j & 0x7f)) / 160;
		if (i < 2)
			i = 2;
		else if (i > 126)
			i = 126;
		return (j & 0xff80) + i;
	}

	public boolean method285(int i, int j, int k, int l, int i1, int j1, int k1, int l1) {
		if (j < k && j < l && j < i1)
			return false;
		if (j > k && j > l && j > i1)
			return false;
		if (i < j1 && i < k1 && i < l1)
			return false;
		if (i > j1 && i > k1 && i > l1)
			return false;
		int i2 = (j - k) * (k1 - j1) - (i - j1) * (l - k);
		int j2 = (j - i1) * (j1 - l1) - (i - l1) * (k - i1);
		int k2 = (j - l) * (l1 - k1) - (i - k1) * (i1 - l);
		return (long) i2 * k2 > 0 && (long) k2 * j2 > 0;
	}

	public void method286(int i) {
		// Distant terrain must not be hidden by walls whose models are outside the classic range.
		int j = anIntArray488[anInt462];
		CullingCluster aclass39[] = aClass39ArrayArray489[anInt462];
		if (i < 2 || i > 2)
			aBoolean441 = !aBoolean441;
		anInt490 = 0;
		for (int k = 0; k < j; k++) {
			CullingCluster class39 = aclass39[k];
			if (class39.anInt679 == 1) {
				int l = (class39.anInt675 - anInt468) + CLASSIC_SCENE_RADIUS;
				if (l < 0 || l > CLASSIC_SCENE_RADIUS * 2)
					continue;
				int k1 = (class39.anInt677 - anInt469) + CLASSIC_SCENE_RADIUS;
				if (k1 < 0)
					k1 = 0;
				int j2 = (class39.anInt678 - anInt469) + CLASSIC_SCENE_RADIUS;
				if (j2 > CLASSIC_SCENE_RADIUS * 2)
					j2 = CLASSIC_SCENE_RADIUS * 2;
				boolean flag = false;
				while (k1 <= j2)
					if (objectVisibility[l][k1++]) {
						flag = true;
						break;
					}
				if (!flag)
					continue;
				int j3 = anInt470 - class39.anInt680;
				if (j3 > 32) {
					class39.anInt686 = 1;
				} else {
					if (j3 >= -32)
						continue;
					class39.anInt686 = 2;
					j3 = -j3;
				}
				class39.anInt689 = (class39.anInt682 - anInt472 << 8) / j3;
				class39.anInt690 = (class39.anInt683 - anInt472 << 8) / j3;
				class39.anInt691 = (class39.anInt684 - anInt471 << 8) / j3;
				class39.anInt692 = (class39.anInt685 - anInt471 << 8) / j3;
				aClass39Array491[anInt490++] = class39;
				continue;
			}
			if (class39.anInt679 == 2) {
				int i1 = (class39.anInt677 - anInt469) + CLASSIC_SCENE_RADIUS;
				if (i1 < 0 || i1 > CLASSIC_SCENE_RADIUS * 2)
					continue;
				int l1 = (class39.anInt675 - anInt468) + CLASSIC_SCENE_RADIUS;
				if (l1 < 0)
					l1 = 0;
				int k2 = (class39.anInt676 - anInt468) + CLASSIC_SCENE_RADIUS;
				if (k2 > CLASSIC_SCENE_RADIUS * 2)
					k2 = CLASSIC_SCENE_RADIUS * 2;
				boolean flag1 = false;
				while (l1 <= k2)
					if (objectVisibility[l1++][i1]) {
						flag1 = true;
						break;
					}
				if (!flag1)
					continue;
				int k3 = anInt472 - class39.anInt682;
				if (k3 > 32) {
					class39.anInt686 = 3;
				} else {
					if (k3 >= -32)
						continue;
					class39.anInt686 = 4;
					k3 = -k3;
				}
				class39.anInt687 = (class39.anInt680 - anInt470 << 8) / k3;
				class39.anInt688 = (class39.anInt681 - anInt470 << 8) / k3;
				class39.anInt691 = (class39.anInt684 - anInt471 << 8) / k3;
				class39.anInt692 = (class39.anInt685 - anInt471 << 8) / k3;
				aClass39Array491[anInt490++] = class39;
			} else if (class39.anInt679 == 4) {
				int j1 = class39.anInt684 - anInt471;
				if (j1 > 128) {
					int i2 = (class39.anInt677 - anInt469) + CLASSIC_SCENE_RADIUS;
					if (i2 < 0)
						i2 = 0;
					int l2 = (class39.anInt678 - anInt469) + CLASSIC_SCENE_RADIUS;
					if (l2 > CLASSIC_SCENE_RADIUS * 2)
						l2 = CLASSIC_SCENE_RADIUS * 2;
					if (i2 <= l2) {
						int i3 = (class39.anInt675 - anInt468) + CLASSIC_SCENE_RADIUS;
						if (i3 < 0)
							i3 = 0;
						int l3 = (class39.anInt676 - anInt468) + CLASSIC_SCENE_RADIUS;
						if (l3 > CLASSIC_SCENE_RADIUS * 2)
							l3 = CLASSIC_SCENE_RADIUS * 2;
						boolean flag2 = false;
						label0: for (int i4 = i3; i4 <= l3; i4++) {
							for (int j4 = i2; j4 <= l2; j4++) {
								if (!objectVisibility[i4][j4])
									continue;
								flag2 = true;
								break label0;
							}

						}

						if (flag2) {
							class39.anInt686 = 5;
							class39.anInt687 = (class39.anInt680 - anInt470 << 8) / j1;
							class39.anInt688 = (class39.anInt681 - anInt470 << 8) / j1;
							class39.anInt689 = (class39.anInt682 - anInt472 << 8) / j1;
							class39.anInt690 = (class39.anInt683 - anInt472 << 8) / j1;
							aClass39Array491[anInt490++] = class39;
						}
					}
				}
			}
		}

	}

	public boolean method287(int i, int j, int k) {
		int l = anIntArrayArrayArray460[i][j][k];
		if (l == -anInt463)
			return false;
		if (l == anInt463)
			return true;
		int i1 = j << 7;
		int j1 = k << 7;
		if (method291(i1 + 1, anIntArrayArrayArray455[i][j][k], j1 + 1)
				&& method291((i1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][k], j1 + 1)
				&& method291((i1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][k + 1], (j1 + 128) - 1)
				&& method291(i1 + 1, anIntArrayArrayArray455[i][j][k + 1], (j1 + 128) - 1)) {
			anIntArrayArrayArray460[i][j][k] = anInt463;
			return true;
		} else {
			anIntArrayArrayArray460[i][j][k] = -anInt463;
			return false;
		}
	}

	public boolean method288(int i, int j, int k, int l) {
		if (!method287(i, j, k))
			return false;
		int i1 = j << 7;
		int j1 = k << 7;
		int k1 = anIntArrayArrayArray455[i][j][k] - 1;
		int l1 = k1 - 120;
		int i2 = k1 - 230;
		int j2 = k1 - 238;
		if (l < 16) {
			if (l == 1) {
				if (i1 > anInt470) {
					if (!method291(i1, k1, j1))
						return false;
					if (!method291(i1, k1, j1 + 128))
						return false;
				}
				if (i > 0) {
					if (!method291(i1, l1, j1))
						return false;
					if (!method291(i1, l1, j1 + 128))
						return false;
				}
				if (!method291(i1, i2, j1))
					return false;
				return method291(i1, i2, j1 + 128);
			}
			if (l == 2) {
				if (j1 < anInt472) {
					if (!method291(i1, k1, j1 + 128))
						return false;
					if (!method291(i1 + 128, k1, j1 + 128))
						return false;
				}
				if (i > 0) {
					if (!method291(i1, l1, j1 + 128))
						return false;
					if (!method291(i1 + 128, l1, j1 + 128))
						return false;
				}
				if (!method291(i1, i2, j1 + 128))
					return false;
				return method291(i1 + 128, i2, j1 + 128);
			}
			if (l == 4) {
				if (i1 < anInt470) {
					if (!method291(i1 + 128, k1, j1))
						return false;
					if (!method291(i1 + 128, k1, j1 + 128))
						return false;
				}
				if (i > 0) {
					if (!method291(i1 + 128, l1, j1))
						return false;
					if (!method291(i1 + 128, l1, j1 + 128))
						return false;
				}
				if (!method291(i1 + 128, i2, j1))
					return false;
				return method291(i1 + 128, i2, j1 + 128);
			}
			if (l == 8) {
				if (j1 > anInt472) {
					if (!method291(i1, k1, j1))
						return false;
					if (!method291(i1 + 128, k1, j1))
						return false;
				}
				if (i > 0) {
					if (!method291(i1, l1, j1))
						return false;
					if (!method291(i1 + 128, l1, j1))
						return false;
				}
				if (!method291(i1, i2, j1))
					return false;
				return method291(i1 + 128, i2, j1);
			}
		}
		if (!method291(i1 + 64, j2, j1 + 64))
			return false;
		if (l == 16)
			return method291(i1, i2, j1 + 128);
		if (l == 32)
			return method291(i1 + 128, i2, j1 + 128);
		if (l == 64)
			return method291(i1 + 128, i2, j1);
		if (l == 128) {
			return method291(i1, i2, j1);
		} else {
			System.out.println("Warning unsupported wall type");
			return true;
		}
	}

	public boolean method289(int i, int j, int k, int l) {
		if (!method287(i, j, k))
			return false;
		int i1 = j << 7;
		int j1 = k << 7;
		return method291(i1 + 1, anIntArrayArrayArray455[i][j][k] - l, j1 + 1)
				&& method291((i1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][k] - l, j1 + 1)
				&& method291((i1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][k + 1] - l, (j1 + 128) - 1)
				&& method291(i1 + 1, anIntArrayArrayArray455[i][j][k + 1] - l, (j1 + 128) - 1);
	}

	public boolean method290(int i, int j, int k, int l, int i1, int j1) {
		if (j == k && l == i1) {
			if (!method287(i, j, l))
				return false;
			int k1 = j << 7;
			int i2 = l << 7;
			return method291(k1 + 1, anIntArrayArrayArray455[i][j][l] - j1, i2 + 1)
					&& method291((k1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][l] - j1, i2 + 1)
					&& method291((k1 + 128) - 1, anIntArrayArrayArray455[i][j + 1][l + 1] - j1, (i2 + 128) - 1)
					&& method291(k1 + 1, anIntArrayArrayArray455[i][j][l + 1] - j1, (i2 + 128) - 1);
		}
		for (int l1 = j; l1 <= k; l1++) {
			for (int j2 = l; j2 <= i1; j2++)
				if (anIntArrayArrayArray460[i][l1][j2] == -anInt463)
					return false;

		}

		int k2 = (j << 7) + 1;
		int l2 = (l << 7) + 2;
		int i3 = anIntArrayArrayArray455[i][j][l] - j1;
		if (!method291(k2, i3, l2))
			return false;
		int j3 = (k << 7) - 1;
		if (!method291(j3, i3, l2))
			return false;
		int k3 = (i1 << 7) - 1;
		if (!method291(k2, i3, k3))
			return false;
		return method291(j3, i3, k3);
	}

	public boolean method291(int i, int j, int k) {
		for (int l = 0; l < anInt490; l++) {
			CullingCluster class39 = aClass39Array491[l];
			if (class39.anInt686 == 1) {
				int i1 = class39.anInt680 - i;
				if (i1 > 0) {
					int j2 = class39.anInt682 + (class39.anInt689 * i1 >> 8);
					int k3 = class39.anInt683 + (class39.anInt690 * i1 >> 8);
					int l4 = class39.anInt684 + (class39.anInt691 * i1 >> 8);
					int i6 = class39.anInt685 + (class39.anInt692 * i1 >> 8);
					if (k >= j2 && k <= k3 && j >= l4 && j <= i6)
						return true;
				}
			} else if (class39.anInt686 == 2) {
				int j1 = i - class39.anInt680;
				if (j1 > 0) {
					int k2 = class39.anInt682 + (class39.anInt689 * j1 >> 8);
					int l3 = class39.anInt683 + (class39.anInt690 * j1 >> 8);
					int i5 = class39.anInt684 + (class39.anInt691 * j1 >> 8);
					int j6 = class39.anInt685 + (class39.anInt692 * j1 >> 8);
					if (k >= k2 && k <= l3 && j >= i5 && j <= j6)
						return true;
				}
			} else if (class39.anInt686 == 3) {
				int k1 = class39.anInt682 - k;
				if (k1 > 0) {
					int l2 = class39.anInt680 + (class39.anInt687 * k1 >> 8);
					int i4 = class39.anInt681 + (class39.anInt688 * k1 >> 8);
					int j5 = class39.anInt684 + (class39.anInt691 * k1 >> 8);
					int k6 = class39.anInt685 + (class39.anInt692 * k1 >> 8);
					if (i >= l2 && i <= i4 && j >= j5 && j <= k6)
						return true;
				}
			} else if (class39.anInt686 == 4) {
				int l1 = k - class39.anInt682;
				if (l1 > 0) {
					int i3 = class39.anInt680 + (class39.anInt687 * l1 >> 8);
					int j4 = class39.anInt681 + (class39.anInt688 * l1 >> 8);
					int k5 = class39.anInt684 + (class39.anInt691 * l1 >> 8);
					int l6 = class39.anInt685 + (class39.anInt692 * l1 >> 8);
					if (i >= i3 && i <= j4 && j >= k5 && j <= l6)
						return true;
				}
			} else if (class39.anInt686 == 5) {
				int i2 = j - class39.anInt684;
				if (i2 > 0) {
					int j3 = class39.anInt680 + (class39.anInt687 * i2 >> 8);
					int k4 = class39.anInt681 + (class39.anInt688 * i2 >> 8);
					int l5 = class39.anInt682 + (class39.anInt689 * i2 >> 8);
					int i7 = class39.anInt683 + (class39.anInt690 * i2 >> 8);
					if (i >= j3 && i <= k4 && k >= l5 && k <= i7)
						return true;
				}
			}
		}

		return false;
	}
}
