package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
	
	@Test
	void testSimpleFronting() {
		FrontManager manager = new FrontManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		Alter alter5 = new Alter("mno", "345");
		
		manager.addAlterToFront(alter1, FrontStatus.FRONTING, "first");
		wait(50);
		manager.addAlterToFront(alter1, FrontStatus.COCON, "switch1");
		wait(50);
		assertTrue(manager.removeAlterFromFront(alter1));
		assertFalse(manager.removeAlterFromFront(alter1));
		
		Iterator<FrontEntry> iter = manager.getFrontHistory(alter1).iterator();
		assertTrue(iter.hasNext());
		FrontEntry val = iter.next();
		assertEquals("switch1", val.note);
		assertEquals(FrontStatus.COCON, val.type);
		assertTrue(iter.hasNext());
		val = iter.next();
		assertEquals("first", val.note);
		assertEquals(FrontStatus.FRONTING, val.type);
		assertFalse(iter.hasNext());
		
		assertFalse(manager.getFrontHistory(alter2).iterator().hasNext());

		manager.addAlterToFront(alter2, FrontStatus.FRONTING, "2->front");
		wait(50);
		manager.addAlterToFront(alter3, FrontStatus.COFRONTING, "3->cofront");
		wait(50);
		manager.addAlterToFront(alter4, FrontStatus.COCON, "4->cocon");
		wait(50);
		manager.addAlterToFront(alter1, FrontStatus.PASSIVE_INFLUENCE, "1->passive");
		wait(50);
		// this shouldnt change anything:
		manager.addAlterToFront(alter1, FrontStatus.PASSIVE_INFLUENCE, "1->passive");
		
		Set<Alter> currentFronters = manager.getCurrentFronters();
		assertEquals(4, currentFronters.size());
		assertTrue(currentFronters.contains(alter1));
		assertTrue(currentFronters.contains(alter2));
		assertTrue(currentFronters.contains(alter3));
		assertTrue(currentFronters.contains(alter4));
		assertFalse(currentFronters.contains(alter5));
		
		FrontEntry entry = manager.getCurrentFrontStatus(alter1);
		assertEquals(FrontStatus.PASSIVE_INFLUENCE, entry.type);

		entry = manager.getCurrentFrontStatus(alter2);
		assertEquals(FrontStatus.FRONTING, entry.type);

		entry = manager.getCurrentFrontStatus(alter3);
		assertEquals(FrontStatus.COFRONTING, entry.type);

		entry = manager.getCurrentFrontStatus(alter4);
		assertEquals(FrontStatus.COCON, entry.type);
		
		wait(50);
		manager.addAlterToFront(alter1, FrontStatus.COFRONTING, "1->cofront");

		entry = manager.getCurrentFrontStatus(alter1);
		assertEquals(FrontStatus.COFRONTING, entry.type);
		
		assertNull(manager.getCurrentFrontStatus(alter5));
		
		manager.removeAlterFromFront(alter4);
		wait(50);
		manager.removeAlterFromFront(alter3);
		wait(50);
		manager.removeAlterFromFront(alter2);
		wait(50);
		manager.removeAlterFromFront(alter1);
		wait(50);
		
		assertNull(manager.getCurrentFrontStatus(alter1));
		assertNull(manager.getCurrentFrontStatus(alter2));
		assertNull(manager.getCurrentFrontStatus(alter3));
		assertNull(manager.getCurrentFrontStatus(alter4));
		assertNull(manager.getCurrentFrontStatus(alter5));
		
//		List<FrontEntry> entries = manager.getFrontHistoryList(alter1);
//		for (FrontEntry e : entries) {
//			System.out.println(e);
//		}
//		assertEquals(4, entries.size());
		iter = manager.getFrontHistory(alter1).iterator();
		assertTrue(iter.hasNext());
		val = iter.next();
		assertEquals("1->cofront", val.note);
		assertEquals(FrontStatus.COFRONTING, val.type);
		assertTrue(iter.hasNext());
		val = iter.next();
		assertEquals("1->passive", val.note);
		assertEquals(FrontStatus.PASSIVE_INFLUENCE, val.type);
		assertTrue(iter.hasNext());
		val = iter.next();
		assertEquals("switch1", val.note);
		assertEquals(FrontStatus.COCON, val.type);
		assertTrue(iter.hasNext());
		val = iter.next();
		assertEquals("first", val.note);
		assertEquals(FrontStatus.FRONTING, val.type);
		assertFalse(iter.hasNext());
	}
	
	@Test
	void testSimpleSearchByTime() {
		FrontManager manager = new FrontManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter5 = new Alter("mno", "345");
		assertTrue(manager.getAllFrontHistoryBefore(LocalDateTime.now()).isEmpty());
		assertTrue(manager.getAllFrontHistoryAfter(LocalDateTime.now()).isEmpty());
		
//		LocalDateTime t1 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.FRONTING, "1->front");
		wait(20);
//		LocalDateTime t2 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter2, FrontStatus.PASSIVE_INFLUENCE, "2->passive");
		wait(20);
		LocalDateTime t3 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter3, FrontStatus.COCON, "3->cocon");
		manager.removeAlterFromFront(alter1);
		wait(20);
		LocalDateTime t4 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.COFRONTING, "1->cofront");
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
		Iterator<FrontEntry> iter = manager.getFrontHistory(alter1).iterator();
		assertTrue(iter.hasNext());
		assertEquals("1->cofront", iter.next().note);
		assertTrue(iter.hasNext());
		assertEquals("1->front", iter.next().note);
		assertFalse(iter.hasNext());

		iter = manager.getFrontHistory(alter2).iterator();
		assertTrue(iter.hasNext());
		assertEquals("2->passive", iter.next().note);
		assertFalse(iter.hasNext());
		
		iter = manager.getFrontHistory(alter3).iterator();
		assertTrue(iter.hasNext());
		assertEquals("3->cocon", iter.next().note);
		assertFalse(iter.hasNext());
		
//		System.out.println("--here--");
		List<FrontEntry> entries = manager.getFrontHistoryBefore(alter1, t4);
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
	
	@Test
	void testDeleteEntry() {
		FrontManager manager = new FrontManager();
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		assertTrue(manager.getAllFrontHistoryBefore(LocalDateTime.now()).isEmpty());
		assertTrue(manager.getAllFrontHistoryAfter(LocalDateTime.now()).isEmpty());
		
//		LocalDateTime t1 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.FRONTING, "1->front");
		wait(20);
//		LocalDateTime t2 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter2, FrontStatus.PASSIVE_INFLUENCE, "2->passive");
		wait(20);
//		LocalDateTime t3 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter3, FrontStatus.COCON, "3->cocon");
		manager.removeAlterFromFront(alter1);
		wait(20);
//		LocalDateTime t4 = LocalDateTime.now();
		wait(20);
		manager.addAlterToFront(alter1, FrontStatus.COFRONTING, "1->cofront");
		wait(20);
		LocalDateTime t5 = LocalDateTime.now();
		wait(20);
		manager.removeAlterFromFront(alter1);
		manager.removeAlterFromFront(alter2);
		manager.removeAlterFromFront(alter3);
		
		assertFalse(manager.removeEntry(null));
		FrontEntry doesntExist = new FrontEntry(alter4, FrontStatus.COCON, "does not exist");
		assertFalse(manager.removeEntry(doesntExist));
		
		List<FrontEntry> entries = manager.getFrontHistoryBefore(alter1, t5);
		assertEquals(2, entries.size());
		assertEquals("1->cofront", entries.get(0).note);
		assertEquals("1->front", entries.get(1).note);
		
		manager.removeEntry(entries.get(0));
		
		entries = manager.getFrontHistoryBefore(alter1, t5);
		assertEquals(1, entries.size());
		assertEquals("1->front", entries.get(0).note);

		doesntExist = new FrontEntry(alter1, FrontStatus.FRONTING, "does not exist");
		assertFalse(manager.removeEntry(doesntExist));
	}
	
//	@Test
	void testSearchByType() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		Map<Alter, List<FrontEntry>> entries = new HashMap<Alter, List<FrontEntry>>();
		entries.put(alter1, new ArrayList<FrontEntry>());
		entries.put(alter2, new ArrayList<FrontEntry>());
		entries.put(alter3, new ArrayList<FrontEntry>());
		
		List<FrontEntry> alter1Entries = entries.get(alter1);
		List<FrontEntry> alter2Entries = entries.get(alter2);
		List<FrontEntry> alter3Entries = entries.get(alter3);
		
		for (int i = 0; i < 5000000; i++) {
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.FRONTING, "FRONT: " + String.valueOf(i)));

			alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.COCON, "COCON: " + String.valueOf(i)));
			
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.COFRONTING, "COFRONTING: " + String.valueOf(i)));
		}
		FrontManager manager = new FrontManager(new FrontHistoryManager(entries));
		
		assertEquals(5000000, manager.getFrontHistory(alter1).size());
		
		alter1Entries = manager.searchByType(alter1, FrontStatus.COCON);
		while (manager.isTypeSearching()) {}
		assertTrue(alter1Entries.isEmpty());
		
		alter1Entries = manager.searchByType(alter1, FrontStatus.FRONTING);
		while (manager.isTypeSearching()) {}
		assertEquals(5000000, alter1Entries.size());
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals(FrontStatus.FRONTING, entry.type);
		}
		
		
		alter2Entries = manager.searchByType(alter2, FrontStatus.COFRONTING);
		while (manager.isTypeSearching()) {}
		assertTrue(alter2Entries.isEmpty());
		
		alter2Entries = manager.searchByType(alter2, FrontStatus.COCON);
		while (manager.isTypeSearching()) {}
		assertEquals(5000000, alter2Entries.size());
		for (FrontEntry entry : alter2Entries) {
			assertEquals(alter2, entry.alter);
			assertEquals(FrontStatus.COCON, entry.type);
		}
		
		
		alter3Entries = manager.searchByType(alter3, FrontStatus.COCON);
		while (manager.isTypeSearching()) {}
		assertTrue(alter3Entries.isEmpty());
		
		alter3Entries = manager.searchByType(alter3, FrontStatus.COFRONTING);
		while (manager.isTypeSearching()) {}
		assertEquals(5000000, alter3Entries.size());
		for (FrontEntry entry : alter3Entries) {
			assertEquals(alter3, entry.alter);
			assertEquals(FrontStatus.COFRONTING, entry.type);
		}
	}
	
	@Test
	void testSearchByTypeMap() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");

		Map<Alter, List<FrontEntry>> entries = new HashMap<Alter, List<FrontEntry>>();
		entries.put(alter1, new LinkedList<FrontEntry>());
		entries.put(alter2, new LinkedList<FrontEntry>());
		entries.put(alter3, new LinkedList<FrontEntry>());
		
		List<FrontEntry> alter1Entries = entries.get(alter1);
		List<FrontEntry> alter2Entries = entries.get(alter2);
		List<FrontEntry> alter3Entries = entries.get(alter3);
		
		for (int i = 0; i < 1000000; i++) {
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.FRONTING, "FRONT: " + String.valueOf(i)));
			alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.COCON, "COCON: " + String.valueOf(i)));
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.COFRONTING, "COFRONTING: " + String.valueOf(i)));
			
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.COCON, "FRONT: " + String.valueOf(i)));
			alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.PASSIVE_INFLUENCE, "COCON: " + String.valueOf(i)));
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.FRONTING, "COFRONTING: " + String.valueOf(i)));
			
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.PASSIVE_INFLUENCE, "FRONT: " + String.valueOf(i)));
			if (i % 2 == 0) {
				alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.FRONTING, "COCON: " + String.valueOf(i)));
			}
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.PASSIVE_INFLUENCE, "COFRONTING: " + String.valueOf(i)));
		}
		FrontManager manager = new FrontManager(new FrontHistoryManager(entries));
		
		Map<Alter, List<FrontEntry>> matches = manager.searchByType(FrontStatus.FRONTING);
		while (manager.isTypeSearching());
		assertEquals(3, matches.size());
		
		alter1Entries = matches.get(alter1);
		
		assertEquals(1000000, alter1Entries.size());
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals(FrontStatus.FRONTING, entry.type);
		}
		
		alter2Entries = matches.get(alter2);
		
		assertEquals(1000000 / 2, alter2Entries.size());
		for (FrontEntry entry : alter2Entries) {
			assertEquals(alter2, entry.alter);
			assertEquals(FrontStatus.FRONTING, entry.type);
		}
		
		alter3Entries = matches.get(alter3);
		
		assertEquals(1000000, alter3Entries.size());
		for (FrontEntry entry : alter3Entries) {
			assertEquals(alter3, entry.alter);
			assertEquals(FrontStatus.FRONTING, entry.type);
		}
		
		matches = manager.searchByType(FrontStatus.COCON);
		while (manager.isTypeSearching());
		assertEquals(3, matches.size());
		assertTrue(matches.get(alter3).isEmpty());
		
		alter1Entries = matches.get(alter1);
		
		assertEquals(1000000, alter1Entries.size());
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals(FrontStatus.COCON, entry.type);
		}
		
		alter2Entries = matches.get(alter2);
		
		assertEquals(1000000, alter2Entries.size());
		for (FrontEntry entry : alter2Entries) {
			assertEquals(alter2, entry.alter);
			assertEquals(FrontStatus.COCON, entry.type);
		}
		

		matches = manager.searchByType(FrontStatus.PASSIVE_INFLUENCE);
		while (manager.isTypeSearching());
		assertEquals(3, matches.size());
		alter1Entries = matches.get(alter1);
		
		assertEquals(1000000, alter1Entries.size());
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals(FrontStatus.PASSIVE_INFLUENCE, entry.type);
		}
		
		alter2Entries = matches.get(alter2);
		
		assertEquals(1000000, alter2Entries.size());
		for (FrontEntry entry : alter2Entries) {
			assertEquals(alter2, entry.alter);
			assertEquals(FrontStatus.PASSIVE_INFLUENCE, entry.type);
		}
		
		alter3Entries = matches.get(alter3);
		
		assertEquals(1000000, alter3Entries.size());
		for (FrontEntry entry : alter3Entries) {
			assertEquals(alter3, entry.alter);
			assertEquals(FrontStatus.PASSIVE_INFLUENCE, entry.type);
		}
		
		matches = manager.searchByType(FrontStatus.COFRONTING);
		while (manager.isTypeSearching());
		assertEquals(3, matches.size());
		assertTrue(matches.get(alter1).isEmpty());
		assertTrue(matches.get(alter2).isEmpty());
		alter3Entries = matches.get(alter3);
		
		assertEquals(1000000, alter3Entries.size());
		for (FrontEntry entry : alter3Entries) {
			assertEquals(alter3, entry.alter);
			assertEquals(FrontStatus.COFRONTING, entry.type);
		}
	}
	
	@Test
	void testSearchByContent() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		Map<Alter, List<FrontEntry>> entries = new HashMap<Alter, List<FrontEntry>>();
		entries.put(alter1, new ArrayList<FrontEntry>());
		entries.put(alter2, new ArrayList<FrontEntry>());
		entries.put(alter3, new ArrayList<FrontEntry>());
		
		List<FrontEntry> alter1Entries = entries.get(alter1);
		List<FrontEntry> alter2Entries = entries.get(alter2);
		List<FrontEntry> alter3Entries = entries.get(alter3);
		
		int numEntries = 3000000;
		
		for (int i = 0; i < numEntries; i++) {
			int remainder = i % 5;
			
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.FRONTING, "VALUE: " + String.valueOf(remainder)));

			alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.COCON, "REMAINDER: " + String.valueOf(remainder)));
			
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.COFRONTING, "NUMBER: " + String.valueOf(remainder)));
		}
		FrontManager manager = new FrontManager(new FrontHistoryManager(entries));

		assertEquals(numEntries, manager.getFrontHistory(alter1).size());
		assertEquals(numEntries, manager.getFrontHistory(alter2).size());
		assertEquals(numEntries, manager.getFrontHistory(alter3).size());
		
		alter1Entries = manager.searchByContent(alter1, "fish");
		while (manager.isContentSearching()) {}
		assertTrue(alter1Entries.isEmpty());
		
		alter1Entries = manager.searchByContent(alter1, "value");
		while (manager.isContentSearching()) {}
		assertEquals(numEntries, alter1Entries.size());
		int counter = 0;
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals("VALUE: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		for (int i = 0; i < 5; i++) {
			alter1Entries = manager.searchByContent(alter1, String.valueOf(i));
			while (manager.isContentSearching()) {}
			assertEquals(numEntries / 5, alter1Entries.size());
			for (FrontEntry entry : alter1Entries) {
				assertEquals(alter1, entry.alter);
				assertEquals("VALUE: " + String.valueOf(i), entry.note);
			}
		}
		
		alter2Entries = manager.searchByContent(alter2, "fish");
		while (manager.isContentSearching()) {}
		assertTrue(alter2Entries.isEmpty());
		
		alter2Entries = manager.searchByContent(alter2, "remAINdEr");
		while (manager.isContentSearching()) {}
		assertEquals(numEntries, alter2Entries.size());
		counter = 0;
		for (FrontEntry entry : alter2Entries) {
			assertEquals(alter2, entry.alter);
			assertEquals("REMAINDER: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		for (int i = 0; i < 5; i++) {
			alter2Entries = manager.searchByContent(alter2, String.valueOf(i));
			while (manager.isContentSearching()) {}
			assertEquals(numEntries / 5, alter2Entries.size());
			for (FrontEntry entry : alter2Entries) {
				assertEquals(alter2, entry.alter);
				assertEquals("REMAINDER: " + String.valueOf(i), entry.note);
			}
		}
		
		alter3Entries = manager.searchByContent(alter3, "fish");
		while (manager.isContentSearching()) {}
		assertTrue(alter3Entries.isEmpty());
		
		alter3Entries = manager.searchByContent(alter3, "mbe");
		while (manager.isContentSearching()) {}
		assertEquals(numEntries, alter3Entries.size());
		counter = 0;
		for (FrontEntry entry : alter3Entries) {
			assertEquals(alter3, entry.alter);
			assertEquals("NUMBER: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		for (int i = 0; i < 5; i++) {
			alter3Entries = manager.searchByContent(alter3, String.valueOf(i));
			while (manager.isContentSearching()) {}
			assertEquals(numEntries / 5, alter3Entries.size());
			for (FrontEntry entry : alter3Entries) {
				assertEquals(alter3, entry.alter);
				assertEquals("NUMBER: " + String.valueOf(i), entry.note);
			}
		}
	}
	
	@Test
	void testSearchByContentMap() {
		Alter alter1 = new Alter("abc", "123");
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		
		Map<Alter, List<FrontEntry>> entries = new HashMap<Alter, List<FrontEntry>>();
		entries.put(alter1, new ArrayList<FrontEntry>());
		entries.put(alter2, new ArrayList<FrontEntry>());
		entries.put(alter3, new ArrayList<FrontEntry>());
		
		List<FrontEntry> alter1Entries = entries.get(alter1);
		List<FrontEntry> alter2Entries = entries.get(alter2);
		List<FrontEntry> alter3Entries = entries.get(alter3);
		
		int numEntries = 3000000;
		
		for (int i = 0; i < numEntries; i++) {
			int remainder = i % 5;
			
			alter1Entries.addLast(new FrontEntry(alter1, FrontStatus.FRONTING, "VALUE: " + String.valueOf(remainder)));

			alter2Entries.addLast(new FrontEntry(alter2, FrontStatus.COCON, "REMAINDER: " + String.valueOf(remainder)));
			
			alter3Entries.addLast(new FrontEntry(alter3, FrontStatus.COFRONTING, "NUMBER: " + String.valueOf(remainder)));
		}
		FrontManager manager = new FrontManager(new FrontHistoryManager(entries));

		assertEquals(numEntries, manager.getFrontHistory(alter1).size());
		assertEquals(numEntries, manager.getFrontHistory(alter2).size());
		assertEquals(numEntries, manager.getFrontHistory(alter3).size());
		
		Map<Alter, List<FrontEntry>> matches = manager.searchByContent("fish");
		assertEquals(3, matches.size());
		assertTrue(matches.get(alter1).isEmpty());
		assertTrue(matches.get(alter2).isEmpty());
		assertTrue(matches.get(alter3).isEmpty());
		
		matches = manager.searchByContent("alu");
		while(manager.isContentSearching());
		assertEquals(3, matches.size());
		assertFalse(matches.get(alter1).isEmpty());
		assertTrue(matches.get(alter2).isEmpty());
		assertTrue(matches.get(alter3).isEmpty());
		
		List<FrontEntry> alter1Matches = matches.get(alter1);
		assertEquals(numEntries, alter1Matches.size());
		int counter = 0;
		for (FrontEntry entry : alter1Entries) {
			assertEquals(alter1, entry.alter);
			assertEquals("VALUE: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		matches = manager.searchByContent("nde");
		while(manager.isContentSearching());
		assertEquals(3, matches.size());
		assertTrue(matches.get(alter1).isEmpty());
		assertFalse(matches.get(alter2).isEmpty());
		assertTrue(matches.get(alter3).isEmpty());
		
		List<FrontEntry> alter2Matches = matches.get(alter2);
		assertEquals(numEntries, alter2Matches.size());
		counter = 0;
		for (FrontEntry entry : alter2Matches) {
			assertEquals(alter2, entry.alter);
			assertEquals("REMAINDER: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		matches = manager.searchByContent("mbe");
		while(manager.isContentSearching());
		assertEquals(3, matches.size());
		assertTrue(matches.get(alter1).isEmpty());
		assertTrue(matches.get(alter2).isEmpty());
		assertFalse(matches.get(alter3).isEmpty());
		
		List<FrontEntry> alter3Matches = matches.get(alter3);
		assertEquals(numEntries, alter3Matches.size());
		counter = 0;
		for (FrontEntry entry : alter3Matches) {
			assertEquals(alter3, entry.alter);
			assertEquals("NUMBER: " + String.valueOf(counter % 5), entry.note);
			counter++;
		}
		
		for (int i = 0; i < 5; i++) {
			matches = manager.searchByContent(String.valueOf(i));
			// fancy logic
			// this should still work c:
			assertEquals(3, matches.size());
			alter1Entries = matches.get(alter1);
			alter2Entries = matches.get(alter2);
			alter3Entries = matches.get(alter3);
			while (manager.isContentSearching()) {}
			assertEquals(numEntries / 5, alter1Entries.size());
			assertEquals(numEntries / 5, alter2Entries.size());
			assertEquals(numEntries / 5, alter3Entries.size());
			
			for (FrontEntry entry : alter1Entries) {
				assertEquals(alter1, entry.alter);
				assertEquals("VALUE: " + String.valueOf(i), entry.note);
			}
			
			for (FrontEntry entry : alter2Entries) {
				assertEquals(alter2, entry.alter);
				assertEquals("REMAINDER: " + String.valueOf(i), entry.note);
			}
			
			for (FrontEntry entry : alter3Entries) {
				assertEquals(alter3, entry.alter);
				assertEquals("NUMBER: " + String.valueOf(i), entry.note);
			}
		}
	}
}
