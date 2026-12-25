package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;

class FrontManagerTest {
	private void wait(int ms) {
        try {
			Thread.sleep(ms, 0);
		} catch (InterruptedException e) {
			fail();
		}
	}
	
//	@Test
	void testSimpleFronting() {
		FrontManager manager = new FrontManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_FRONTING, "first");
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_PASSIVE, "switch1");
		assertTrue(manager.removeAlterFromFront(alter1));
		assertFalse(manager.removeAlterFromFront(alter1));
		
		List<FrontEntry> entries = manager.getFrontHistory(alter1);
		assertEquals(2, entries.size());
		assertEquals("switch1", entries.get(0).note);
		assertEquals(FrontStatus.CURRENTLY_PASSIVE, entries.get(0).type);
		assertEquals("first", entries.get(1).note);
		assertEquals(FrontStatus.CURRENTLY_FRONTING, entries.get(1).type);
		
		assertTrue(manager.getFrontHistory(alter2).isEmpty());

		manager.addAlterToFront(alter2, FrontStatus.CURRENTLY_FRONTING, "2->front");
		manager.addAlterToFront(alter3, FrontStatus.CURRENTLY_COFRONTING, "3->cofront");
		manager.addAlterToFront(alter4, FrontStatus.CURRENTLY_COCON, "4->cocon");
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_PASSIVE, "1->passive");
		
		FrontEntry entry = manager.getCurrentFrontStatus(alter1);
		assertEquals(FrontStatus.CURRENTLY_PASSIVE, entry.type);

		entry = manager.getCurrentFrontStatus(alter2);
		assertEquals(FrontStatus.CURRENTLY_FRONTING, entry.type);

		entry = manager.getCurrentFrontStatus(alter3);
		assertEquals(FrontStatus.CURRENTLY_COFRONTING, entry.type);

		entry = manager.getCurrentFrontStatus(alter4);
		assertEquals(FrontStatus.CURRENTLY_COCON, entry.type);
		
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_COFRONTING, "1->cofront");

		entry = manager.getCurrentFrontStatus(alter1);
		assertEquals(FrontStatus.CURRENTLY_COFRONTING, entry.type);
		
		assertNull(manager.getCurrentFrontStatus(alter5));
		
		manager.removeAlterFromFront(alter4);
		manager.removeAlterFromFront(alter3);
		manager.removeAlterFromFront(alter2);
		manager.removeAlterFromFront(alter1);
		
		assertNull(manager.getCurrentFrontStatus(alter1));
		assertNull(manager.getCurrentFrontStatus(alter2));
		assertNull(manager.getCurrentFrontStatus(alter3));
		assertNull(manager.getCurrentFrontStatus(alter4));
		
		entries = manager.getFrontHistory(alter1);
	}
	
	@Test
	void testSimpleSearchByTime() {
		FrontManager manager = new FrontManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		assertTrue(manager.getAllFrontHistoryBefore(LocalDateTime.now()).isEmpty());
		assertTrue(manager.getAllFrontHistoryAfter(LocalDateTime.now()).isEmpty());
		
		LocalDateTime t1 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_FRONTING, "1->front");
		wait(20);
		LocalDateTime t2 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter2, FrontStatus.CURRENTLY_PASSIVE, "2->passive");
		wait(20);
		LocalDateTime t3 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter3, FrontStatus.CURRENTLY_COCON, "3->cocon");
		manager.removeAlterFromFront(alter1);
		wait(20);
		LocalDateTime t4 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.CURRENTLY_COFRONTING, "1->cofront");
		wait(20);
		LocalDateTime t5 = LocalDateTime.now();
		wait(20);
		manager.removeAlterFromFront(alter1);
		manager.removeAlterFromFront(alter2);
		manager.removeAlterFromFront(alter3);
		/**
		 * should now have:
		 * 1->cofronting
		 * 3->cocon
		 * 2->passive
		 * 1->front
		 * as separate entries, in that order in the search list
		 */
		// sanity check:
		List<FrontEntry> entries = manager.getFrontHistory(alter1);
		assertEquals(2, entries.size());
		assertEquals("1->cofront", entries.get(0).note);
		assertEquals("1->front", entries.get(1).note);
		
		entries = manager.getFrontHistory(alter2);
		assertEquals(1, entries.size());
		assertEquals("2->passive", entries.get(0).note);
		
		entries = manager.getFrontHistory(alter3);
		assertEquals(1, entries.size());
		assertEquals("3->cocon", entries.get(0).note);
		
//		System.out.println("--here--");
		entries = manager.getFrontHistoryBefore(alter1, t4);
		assertEquals(1, entries.size());
		assertEquals("1->front", entries.get(0).note);
		
		entries = manager.getFrontHistoryAfter(alter1, t4);
		assertEquals(1, entries.size());
		assertEquals("1->cofront", entries.get(0).note);
		
		assertTrue(manager.getFrontHistoryBefore(alter5, t5).isEmpty());
		assertTrue(manager.getFrontHistoryAfter(alter5, t5).isEmpty());
		
		Map<Alter, List<FrontEntry>> entriesBefore = manager.getAllFrontHistoryBefore(t4);
		assertEquals(3, entriesBefore.size());
		
		entries = entriesBefore.get(alter1);
		assertEquals(1, entries.size());
		assertEquals("1->front", entries.get(0).note);
		
		entries = entriesBefore.get(alter2);
		assertEquals(1, entries.size());
		assertEquals("2->passive", entries.get(0).note);
		
		entries = entriesBefore.get(alter3);
		assertEquals(1, entries.size());
		assertEquals("3->cocon", entries.get(0).note);

		Map<Alter, List<FrontEntry>> entriesAfter = manager.getAllFrontHistoryAfter(t3);
		assertEquals(2, entriesAfter.size());
		
		entries = entriesAfter.get(alter3);
		assertEquals(1, entries.size());
		assertEquals("3->cocon", entries.get(0).note);
		
		entries = entriesAfter.get(alter1);
		assertEquals(1, entries.size());
		assertEquals("1->cofront", entries.get(0).note);
	}
}
