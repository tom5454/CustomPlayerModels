package com.tom.cpl.math;

/**
 * Double precision helpers for the (x, y, z) Euler triples used by the model
 * format and the editor. The triples are in ZYX order, exactly what
 * {@code new Quaternion(x, y, z, RotationOrder.ZYX, ...)} builds, so a
 * rotation is {@code Rz(z) * Ry(y) * Rx(x)}.
 * <p>
 * Why this exists: going from a rotation back to three angles is ambiguous.
 * Every rotation has two valid ZYX triples, and at y = +-90 degrees (Gimbal
 * lock) x and z are not even separable. Doing the maths in float and picking
 * whichever triple falls out makes the numbers jump around, and a lossy
 * round trip (rotation -> angles -> rounding -> rotation) changes the pose.
 * Everything here works on quaternions and only turns them into angles at the
 * very end, choosing the triple closest to a reference (usually the previous
 * value) so the result stays continuous.
 * <p>
 * Quaternions are {@code {x, y, z, w}} arrays.
 */
public final class EulerMath {
	private static final double TWO_PI = Math.PI * 2;
	/** below this cos(y) x and z can't be told apart reliably and the reference decides */
	private static final double LOCK_EPS = 1e-6;
	/** a candidate "clean" triple must describe the same rotation to within this many degrees */
	private static final double CLEAN_TOLERANCE_DEG = 0.0001;
	private static final double[] CLEAN_STEPS = {5, 1, 0.5, 0.1, 0.01};

	private EulerMath() {
	}

	/** Rotation of the ZYX triple, in radians. */
	public static double[] fromEulerZYX(double x, double y, double z) {
		double sx = Math.sin(x * 0.5), cx = Math.cos(x * 0.5);
		double sy = Math.sin(y * 0.5), cy = Math.cos(y * 0.5);
		double sz = Math.sin(z * 0.5), cz = Math.cos(z * 0.5);
		return new double[] {
				sx * cy * cz - cx * sy * sz,
				cx * sy * cz + sx * cy * sz,
				cx * cy * sz - sx * sy * cz,
				cx * cy * cz + sx * sy * sz
		};
	}

	/** Rotation of {@code angle} radians around one of the unit axes (0 = x, 1 = y, 2 = z). */
	public static double[] axisAngle(int axis, double angle) {
		double s = Math.sin(angle * 0.5), c = Math.cos(angle * 0.5);
		return new double[] {axis == 0 ? s : 0, axis == 1 ? s : 0, axis == 2 ? s : 0, c};
	}

	/** Hamilton product, {@code a} then {@code b} applied the way {@link Quaternion#mul} does ({@code a * b}). */
	public static double[] mul(double[] a, double[] b) {
		return new double[] {
				a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
				a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
				a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
				a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]
		};
	}

	public static double[] conjugate(double[] a) {
		return new double[] {-a[0], -a[1], -a[2], a[3]};
	}

	public static double[] normalize(double[] a) {
		double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2] + a[3] * a[3]);
		if (l < 1e-12)return new double[] {0, 0, 0, 1};
		return new double[] {a[0] / l, a[1] / l, a[2] / l, a[3] / l};
	}

	/** Angle in radians (0 to pi) of the rotation that takes {@code a} to {@code b}. */
	public static double angleBetween(double[] a, double[] b) {
		// acos(dot) loses most of its precision for small angles, atan2 of the
		// relative rotation does not
		double[] r = mul(conjugate(a), b);
		return 2 * Math.atan2(Math.sqrt(r[0] * r[0] + r[1] * r[1] + r[2] * r[2]), Math.abs(r[3]));
	}

	/** Shortest signed distance between two angles, in (-pi, pi]. */
	public static double wrapPi(double a) {
		a = a % TWO_PI;
		if (a > Math.PI)a -= TWO_PI;
		else if (a <= -Math.PI)a += TWO_PI;
		return a;
	}

	public static double[] toEulerZYX(double[] q, double[] ref, double lockedX) {
		q = normalize(q);
		double qx = q[0], qy = q[1], qz = q[2], qw = q[3];

		double sinY = 2 * (qw * qy - qz * qx);
		double m21 = 2 * (qy * qz + qw * qx);
		double m22 = 1 - 2 * (qx * qx + qy * qy);
		double cosY = Math.hypot(m21, m22);
		// atan2 instead of asin: asin is badly conditioned right next to +-90
		double y = Math.atan2(sinY, cosY);
		double x, z;
		if (cosY > LOCK_EPS) {
			x = Math.atan2(m21, m22);
			z = Math.atan2(2 * (qx * qy + qw * qz), 1 - 2 * (qy * qy + qz * qz));
		} else {
			// Gimbal lock: only the combination of x and z matters. Keep x as it was
			// and let z take up the rest, so a part sitting at y = 90 doesn't lose
			// its roll or have its angles reshuffled.
			x = lockedX;
			double[] yx = mul(axisAngle(1, y), axisAngle(0, x));
			double[] zOnly = mul(q, conjugate(yx));
			z = 2 * Math.atan2(zOnly[2], zOnly[3]);
		}

		if (ref == null)return new double[] {x, y, z};

		double[] a = nearTo(x, y, z, ref);
		// the same rotation: (x + pi, pi - y, z + pi)
		double[] b = nearTo(x + Math.PI, Math.PI - y, z + Math.PI, ref);
		return distance(a, ref) <= distance(b, ref) ? a : b;
	}

	private static double[] nearTo(double x, double y, double z, double[] ref) {
		return new double[] {ref[0] + wrapPi(x - ref[0]), ref[1] + wrapPi(y - ref[1]), ref[2] + wrapPi(z - ref[2])};
	}

	private static double distance(double[] a, double[] ref) {
		return Math.abs(a[0] - ref[0]) + Math.abs(a[1] - ref[1]) + Math.abs(a[2] - ref[2]);
	}

	// ---- degree based helpers for the editor ----

	public static double[] toQuaternionDeg(Vec3f zyxDegrees) {
		return fromEulerZYX(Math.toRadians(zyxDegrees.x), Math.toRadians(zyxDegrees.y), Math.toRadians(zyxDegrees.z));
	}

	/**
	 * Rotates by {@code deltaDegrees} around the part's own x, y or z axis,
	 * which is what the rotation gizmo rings do, and returns the new ZYX triple
	 * in degrees. The rotation is composed exactly, so unlike editing the three
	 * angles one by one there are no gimbal lock jumps. The numbers stay close
	 * to {@code eulerDegrees} and are tidied (whole degrees when that is exact,
	 * otherwise limited to 4 decimals).
	 *
	 * @param axis 0 = x, 1 = y, 2 = z
	 */
	public static Vec3f rotateLocalDeg(Vec3f eulerDegrees, int axis, double deltaDegrees) {
		double[] q = normalize(mul(toQuaternionDeg(eulerDegrees), axisAngle(axis, Math.toRadians(deltaDegrees))));
		// turning around x only changes x, so that is the angle to keep moving when locked
		return toCleanDeg(q, eulerDegrees, axis == 0 ? eulerDegrees.x + deltaDegrees : eulerDegrees.x);
	}

	/** @param lockedXDeg x to use if the rotation is in gimbal lock */
	public static Vec3f toCleanDeg(double[] q, Vec3f ref, double lockedXDeg) {
		double[] r = ref == null ? null : new double[] {Math.toRadians(ref.x), Math.toRadians(ref.y), Math.toRadians(ref.z)};
		double[] e = toEulerZYX(q, r, Math.toRadians(lockedXDeg));
		double dx = Math.toDegrees(e[0]), dy = Math.toDegrees(e[1]), dz = Math.toDegrees(e[2]);
		for (double step : CLEAN_STEPS) {
			double cx = Math.round(dx / step) * step, cy = Math.round(dy / step) * step, cz = Math.round(dz / step) * step;
			double[] c = fromEulerZYX(Math.toRadians(cx), Math.toRadians(cy), Math.toRadians(cz));
			if (Math.toDegrees(angleBetween(q, c)) < CLEAN_TOLERANCE_DEG)return new Vec3f((float) cx, (float) cy, (float) cz);
		}
		return new Vec3f((float) (Math.round(dx * 10000) / 10000d), (float) (Math.round(dy * 10000) / 10000d), (float) (Math.round(dz * 10000) / 10000d));
	}
}
