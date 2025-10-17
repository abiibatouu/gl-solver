package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.BiFunction;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

public class TestInterval {
	
	@Test
	void testEmpty() {
		var i = new Interval(20, 10);
		assertTrue(i.isEmpty());
	}

	@Test
	void testFixed() {
		var i = new Interval(20, 20);
		assertTrue(i.isOneValue());
	}

	@Test
	void testAdd() {
		var a = new Interval(20, 30);
		var b = new Interval(-33, -5);
		assertEquals("[-13,25]", a.add(b).toString());
	}

	@Test
	void testSub() {
		var a = new Interval(20, 30);
		var b = new Interval(-33, -5);
		assertEquals("[25,63]", a.sub(b).toString());
	}

	@Test
	void testSubPositive() {
		var a = new Interval(10, 20);
		var b = new Interval(5, 8);
		assertEquals("[2,15]", a.sub(b).toString());
	}

	@Test
	void testSubNegativeResult() {
		var a = new Interval(1, 5);
		var b = new Interval(10, 15);
		assertEquals("[-14,-5]", a.sub(b).toString());
	}

	@Test
	void testMul() {
		var a = new Interval(2, 4);
		var b = new Interval(3, 5);
		assertEquals("[6,20]", a.mul(b).toString());
	}

	@Test
	void testMulWithNegative() {
		var a = new Interval(-3, 2);
		var b = new Interval(-1, 4);
		assertEquals("[-12,8]", a.mul(b).toString());
	}

	@Test
	void testMulZero() {
		var a = new Interval(-2, 3);
		var b = new Interval(0, 0);
		assertEquals("[0,0]", a.mul(b).toString());
	}

	@Test
	void testMulWithZeroInInterval() {
		var a = new Interval(-2, 3);
		var b = new Interval(-1, 2);
		assertEquals("[-4,6]", a.mul(b).toString());
	}

	@Test
	void testDiv() {
		var a = new Interval(10, 20);
		var b = new Interval(2, 5);
		assertEquals("[2,10]", a.div(b).toString());
	}

	@Test
	void testDivWithNegative() {
		var a = new Interval(-10, 15);
		var b = new Interval(-3, -1);
		assertEquals("[-15,10]", a.div(b).toString());
	}

	@Test
	void testDivPositiveByNegative() {
		var a = new Interval(6, 12);
		var b = new Interval(-4, -2);
		assertEquals("[-6,-1]", a.div(b).toString());
	}

	@Test
	void testEmptyOperations() {
		var empty = new Interval(5, 2);
		var normal = new Interval(1, 3);
		
		assertTrue(empty.add(normal).isEmpty());
		assertTrue(normal.add(empty).isEmpty());
		assertTrue(empty.sub(normal).isEmpty());
		assertTrue(normal.sub(empty).isEmpty());
		assertTrue(empty.mul(normal).isEmpty());
		assertTrue(normal.mul(empty).isEmpty());
		assertTrue(empty.div(normal).isEmpty());
		assertTrue(normal.div(empty).isEmpty());
	}

	@Test
	void testIntersection() {
		var a = new Interval(5, 10);
		var b = new Interval(8, 15);
		assertEquals("[8,10]", a.inter(b).toString());
	}

	@Test
	void testIntersectionEmpty() {
		var a = new Interval(1, 5);
		var b = new Interval(10, 15);
		assertTrue(a.inter(b).isEmpty());
	}

	@Test
	void testIntersectionIdentical() {
		var a = new Interval(3, 7);
		var b = new Interval(3, 7);
		assertEquals("[3,7]", a.inter(b).toString());
	}

	@Test
	void testGetters() {
		var i = new Interval(5, 10);
		assertEquals(5, i.getMin());
		assertEquals(10, i.getMax());
		assertEquals(6, i.getSize());
	}

	@Test
	void testContains() {
		var i = new Interval(5, 10);
		assertTrue(i.contains(5));
		assertTrue(i.contains(7));
		assertTrue(i.contains(10));
		assertTrue(!i.contains(4));
		assertTrue(!i.contains(11));
	}

	// Tests exhaustifs par exploration
	private Interval exploreOperation(BiFunction<Integer, Integer, Integer> operation, Interval a, Interval b) {
		if (a.isEmpty() || b.isEmpty()) {
			return new Interval(1, -1); // intervalle vide
		}
		
		int min = Integer.MAX_VALUE;
		int max = Integer.MIN_VALUE;
		boolean hasResult = false;
		
		for (int x = a.getMin(); x <= a.getMax(); x++) {
			for (int y = b.getMin(); y <= b.getMax(); y++) {
				try {
					int result = operation.apply(x, y);
					min = Math.min(min, result);
					max = Math.max(max, result);
					hasResult = true;
				} catch (Exception e) {
					// Ignorer les exceptions (division par zero, etc.)
				}
			}
		}
		
		if (!hasResult) {
			return new Interval(1, -1); // intervalle vide
		}
		
		return new Interval(min, max);
	}

	@Test
	void testExploreAddition() {
		var a = new Interval(3, 10);
		var b = new Interval(-5, 0);
		
		// Test par exploration
		var exploreResult = exploreOperation((x, y) -> x + y, a, b);
		
		// Test par methode normale
		var normalResult = a.add(b);
		
		assertEquals(normalResult.toString(), exploreResult.toString());
	}

	@Test
	void testExploreDivision() {
		var a = new Interval(-10, 10);
		var b = new Interval(-2, 2);
		
		// Test par exploration (gere division par zero)
		var exploreResult = exploreOperation((x, y) -> x / y, a, b);
		
		// Test par methode normale
		var normalResult = a.div(b);
		
		assertEquals(normalResult.toString(), exploreResult.toString());
	}

	@Test
	void testExploreSubtraction() {
		var a = new Interval(1, 5);
		var b = new Interval(10, 15);
		
		var exploreResult = exploreOperation((x, y) -> x - y, a, b);
		var normalResult = a.sub(b);
		
		assertEquals(normalResult.toString(), exploreResult.toString());
	}

	@Test
	void testExploreMultiplication() {
		var a = new Interval(-3, 2);
		var b = new Interval(-1, 4);
		
		var exploreResult = exploreOperation((x, y) -> x * y, a, b);
		var normalResult = a.mul(b);
		
		assertEquals(normalResult.toString(), exploreResult.toString());
	}

	// Construction de tous les intervalles possibles
	private List<Interval> buildAllNotEmptyIntervals(int min, int max) {
		List<Interval> intervals = new ArrayList<>();
		
		for (int i = min; i <= max; i++) {
			for (int j = i; j <= max; j++) {
				intervals.add(new Interval(i, j));
			}
		}
		
		return intervals;
	}

	@Test
	void testBuildAllIntervals() {
		var intervals = buildAllNotEmptyIntervals(0, 9);
		
		// Pour [0,9] on doit avoir: 10 + 9 + 8 + 7 + 6 + 5 + 4 + 3 + 2 + 1 = 55 intervalles
		assertEquals(55, intervals.size());
		
		// Verifions quelques intervalles specifiques
		assertTrue(intervals.contains(new Interval(0, 0))); // [0,0]
		assertTrue(intervals.contains(new Interval(0, 9))); // [0,9]
		assertTrue(intervals.contains(new Interval(9, 9))); // [9,9]
		assertTrue(intervals.contains(new Interval(3, 7))); // [3,7]
	}

	@Test
	void testBuildAllIntervalsSmall() {
		var intervals = buildAllNotEmptyIntervals(1, 3);
		
		// Pour [1,3] on doit avoir: 3 + 2 + 1 = 6 intervalles
		assertEquals(6, intervals.size());
		
		// Verification complete des intervalles
		assertTrue(intervals.contains(new Interval(1, 1)));
		assertTrue(intervals.contains(new Interval(1, 2)));
		assertTrue(intervals.contains(new Interval(1, 3)));
		assertTrue(intervals.contains(new Interval(2, 2)));
		assertTrue(intervals.contains(new Interval(2, 3)));
		assertTrue(intervals.contains(new Interval(3, 3)));
	}

	@Test
	void testBuildAllIntervalsSingle() {
		var intervals = buildAllNotEmptyIntervals(5, 5);
		
		// Pour [5,5] on doit avoir: 1 seul intervalle
		assertEquals(1, intervals.size());
		assertTrue(intervals.contains(new Interval(5, 5)));
	}

	// Test exhaustif de l'addition
	@Test
	void testExhaustiveAddition() {
		// Construction de tous les intervalles dans [-8,8] + intervalle vide
		var intervals = buildAllNotEmptyIntervals(-8, 8);
		intervals.add(new Interval(1, -1)); // ajout de l'intervalle vide
		
		int totalTests = 0;
		int successTests = 0;
		
		// Test de toutes les combinaisons possibles
		for (var a : intervals) {
			for (var b : intervals) {
				totalTests++;
				
				var exploreResult = exploreOperation((x, y) -> x + y, a, b);
				var normalResult = a.add(b);
				
				if (exploreResult.equals(normalResult)) {
					successTests++;
				}
			}
		}
		
		// Verification que tous les tests ont reussi
		assertEquals(totalTests, successTests);
	}

	// Test generalise pour toutes les operations
	private void testBiOperation(BiFunction<Integer, Integer, Integer> intOp,
								 BiFunction<Interval, Interval, Interval> intervalOp,
								 String name) {
		var intervals = buildAllNotEmptyIntervals(-8, 8);
		intervals.add(new Interval(1, -1)); // intervalle vide
		
		int totalTests = 0;
		int successTests = 0;
		
		for (var a : intervals) {
			for (var b : intervals) {
				totalTests++;
				
				var exploreResult = exploreOperation(intOp, a, b);
				var intervalResult = intervalOp.apply(a, b);
				
				if (exploreResult.equals(intervalResult)) {
					successTests++;
				}
			}
		}
		
		assertEquals(totalTests, successTests);
	}

	@Test
	void testExhaustiveOperations() {
		testBiOperation((x, y) -> x + y, (a, b) -> a.add(b), "addition");
		testBiOperation((x, y) -> x - y, (a, b) -> a.sub(b), "soustraction");
		testBiOperation((x, y) -> x * y, (a, b) -> a.mul(b), "multiplication");
		testBiOperation((x, y) -> x / y, (a, b) -> a.div(b), "division");
	}

	@Test
	void testCoverageComplement() {
		// Test inverseMul pour ameliorer la couverture
		var a = new Interval(6, 12);
		var b = new Interval(2, 3);
		var result = a.inverseMul(b);
		assertTrue(result.isNotEmpty());
		
		// Test getSign avec differents cas
		assertEquals(1, new Interval(5, 10).getSign());   // positif
		assertEquals(-1, new Interval(-10, -5).getSign()); // negatif
		assertEquals(0, new Interval(-5, 5).getSign());    // mixte
		
		// Test isInside
		var large = new Interval(0, 10);
		var small = new Interval(3, 7);
		assertTrue(small.isInside(large));
		assertTrue(!large.isInside(small));
		
		// Test init
		var interval = new Interval();
		interval.init(5, 15);
		assertEquals(5, interval.getMin());
		assertEquals(15, interval.getMax());
		
		// Test static empty
		var empty = Interval.empty();
		assertTrue(empty.isEmpty());
	}

}
