package core;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import data.JournalEntry;

class JournalTest {
	private void wait(int ms) {
        try {
			Thread.sleep(ms, 0);
		} catch (InterruptedException e) {
			fail();
		}
	}
	
	@Test
	void testMakeEntry() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(alter, journal.getAlter());
		assertEquals(0, journal.numEntries());
		
		int id1 = journal.makeEntry("first", "first entry");
		assertEquals(1, journal.numEntries());
		
		wait(100);
		int id2 = journal.makeEntry("second", "second entry");
		assertEquals(2, journal.numEntries());
		
		wait(100);
		int id3 = journal.makeEntry("third", "third entry");
		assertEquals(3, journal.numEntries());
		
//		System.out.println(journal.getEntryByID(id1));
		
		assertEquals("first entry", journal.getEntryByID(id1).getContent());
		assertEquals("second entry", journal.getEntryByID(id2).getContent());
		assertEquals("third entry", journal.getEntryByID(id3).getContent());
		
		assertEquals("first", journal.getEntryByID(id1).title);
		assertEquals("second", journal.getEntryByID(id2).title);
		assertEquals("third", journal.getEntryByID(id3).title);
	}
	
	@Test
	void testLatestEntries() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		
		int id1 = journal.makeEntry("first", "first entry", null);
		int id2 = journal.makeEntry("second", "second entry", null);
		int id3 = journal.makeEntry("third", "third entry", null);
		int id4 = journal.makeEntry("fourth", "fourth entry", null);
		int id5 = journal.makeEntry("fifth", "fifth entry", null);
		int id6 = journal.makeEntry("sixth", "sixth entry", null);
		
		List<JournalEntry> recents = journal.getLatestEntries(8);
		assertEquals(6, recents.size());
		
		assertEquals("sixth entry", recents.get(0).getContent());
		assertEquals("fifth entry", recents.get(1).getContent());
		assertEquals("fourth entry", recents.get(2).getContent());
		assertEquals("third entry", recents.get(3).getContent());
		assertEquals("second entry", recents.get(4).getContent());
		assertEquals("first entry", recents.get(5).getContent());
		
		journal.deleteEntry(id3);
		
		recents = journal.getLatestEntries(8);
		assertEquals(5, recents.size());
		
		assertEquals("sixth entry", recents.get(0).getContent());
		assertEquals("fifth entry", recents.get(1).getContent());
		assertEquals("fourth entry", recents.get(2).getContent());
		assertEquals("second entry", recents.get(3).getContent());
		assertEquals("first entry", recents.get(4).getContent());
	}
	
	@Test
	void testEntryAfter() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		assertNull(journal.entryAfter(null));
		JournalEntry m = new JournalEntry(alter, "", "", 10);
		assertNull(journal.entryAfter(m));

		int id1 = journal.makeEntry("first", "first entry", null);
		wait(50);
		int id2 = journal.makeEntry("second", "second entry", null);
		wait(50);
		int id3 = journal.makeEntry("third", "third entry", null);
		wait(50);
		int id4 = journal.makeEntry("fourth", "fourth entry", null);
		wait(50);
		int id5 = journal.makeEntry("fifth", "fifth entry", null);
		wait(50);
		int id6 = journal.makeEntry("sixth", "sixth entry", null);
		
		JournalEntry e1 = journal.getEntryByID(id1);
		JournalEntry e2 = journal.getEntryByID(id2);
		JournalEntry e3 = journal.getEntryByID(id3);
		JournalEntry e4 = journal.getEntryByID(id4);
		JournalEntry e5 = journal.getEntryByID(id5);
		JournalEntry e6 = journal.getEntryByID(id6);
		
		assertEquals(e2, journal.entryAfter(e1));
		assertEquals(e3, journal.entryAfter(e2));
		assertEquals(e4, journal.entryAfter(e3));
		assertEquals(e5, journal.entryAfter(e4));
		assertEquals(e6, journal.entryAfter(e5));
		assertNull(journal.entryAfter(e6));
	}
	
	@Test
	void testEntryBefore() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		assertNull(journal.entryBefore(null));
		JournalEntry m = new JournalEntry(alter, "", "", 10);
		assertNull(journal.entryBefore(m));

		int id1 = journal.makeEntry("first", "first entry", null);
		wait(50);
		int id2 = journal.makeEntry("second", "second entry", null);
		wait(50);
		int id3 = journal.makeEntry("third", "third entry", null);
		wait(50);
		int id4 = journal.makeEntry("fourth", "fourth entry", null);
		wait(50);
		int id5 = journal.makeEntry("fifth", "fifth entry", null);
		wait(50);
		int id6 = journal.makeEntry("sixth", "sixth entry", null);
		
		JournalEntry e1 = journal.getEntryByID(id1);
		JournalEntry e2 = journal.getEntryByID(id2);
		JournalEntry e3 = journal.getEntryByID(id3);
		JournalEntry e4 = journal.getEntryByID(id4);
		JournalEntry e5 = journal.getEntryByID(id5);
		JournalEntry e6 = journal.getEntryByID(id6);
		
		assertNull(journal.entryBefore(e1));
		assertEquals(e1, journal.entryBefore(e2));
		assertEquals(e2, journal.entryBefore(e3));
		assertEquals(e3, journal.entryBefore(e4));
		assertEquals(e4, journal.entryBefore(e5));
		assertEquals(e5, journal.entryBefore(e6));
	}
	
	@Test
	void testDelete() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		assertFalse(journal.deleteEntry(500));
		
		int id1 = journal.makeEntry("first", null);
		int id2 = journal.makeEntry("second", null);
		int id3 = journal.makeEntry("third", null);
		int id4 = journal.makeEntry("fourth", null);
		int id5 = journal.makeEntry("fifth", null);
		int id6 = journal.makeEntry("sixth", null);
		
		JournalEntry toTest = journal.getEntryByID(id2);
		toTest.delete();
		assertFalse(journal.deleteEntry(toTest));
		assertFalse(journal.deleteEntry(-5));
		
		journal.delete();
		assertFalse(journal.isArchived());
		assertTrue(journal.isDeleted());
		
		assertEquals(-1, journal.makeEntry("seventh", null));
		
		assertFalse(journal.deleteEntry(id1));
		assertFalse(journal.deleteEntry(id2));
		assertFalse(journal.deleteEntry(id3));
		assertFalse(journal.deleteEntry(id4));
		assertFalse(journal.deleteEntry(id5));
		assertFalse(journal.deleteEntry(id6));
		assertFalse(journal.deleteEntry(journal.getEntryByID(id6)));
		
		List<JournalEntry> recents = journal.getLatestEntries(8);
		assertNull(recents);
		assertNull(journal.getAllEntries());
		assertTrue(journal.getEntriesBefore(LocalDateTime.now(), 10).isEmpty());
		assertTrue(journal.getEntriesAfter(LocalDateTime.now(), 10).isEmpty());
		assertNull(journal.entryAfter(toTest));
		assertNull(journal.entryBefore(toTest));
		assertNull(journal.search("six"));
	}
	
	@Test
	void testEntriesAfter() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		
		LocalDateTime beforeAll = LocalDateTime.now();
		wait(50);
		int id1 = journal.makeEntry("first", null);
		wait(50);
		int id2 = journal.makeEntry("second", null);
		wait(50);
		LocalDateTime t1 = LocalDateTime.now();
		wait(50);
		int id3 = journal.makeEntry("third", null);
		wait(50);
		int id4 = journal.makeEntry("fourth", null);
		wait(50);
		int id5 = journal.makeEntry("fifth", null);
		wait(50);
		LocalDateTime t2 = LocalDateTime.now();
		wait(50);
		int id6 = journal.makeEntry("sixth", null);
		wait(50);
		// TODO: this code all assumes time advances forward consistently
		// and I am taking NOTHING for granted
		LocalDateTime afterAll = LocalDateTime.now();
		
		JournalEntry m1 = journal.getEntryByID(id1);
		JournalEntry m2 = journal.getEntryByID(id2);
		JournalEntry m3 = journal.getEntryByID(id3);
		JournalEntry m4 = journal.getEntryByID(id4);
		JournalEntry m5 = journal.getEntryByID(id5);
		JournalEntry m6 = journal.getEntryByID(id6);
		
		List<JournalEntry> entries = journal.getEntriesAfter(m3.timestamp, 10);
		assertEquals(3, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		assertEquals(m4, entries.get(2));
		
		journal.deleteEntry(m4);
		entries = journal.getEntriesAfter(m2.timestamp, 10);
		assertEquals(3, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		assertEquals(m3, entries.get(2));
		
		entries = journal.getEntriesAfter(m2.timestamp, 2);
		assertEquals(2, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));

		entries = journal.getEntriesAfter(m6.timestamp, 5);
		assertTrue(entries.isEmpty());
		entries = journal.getEntriesAfter(m6.timestamp, 0);
		assertTrue(entries.isEmpty());
		
		entries = journal.getEntriesAfter(t2, 5);
		assertEquals(1, entries.size());
		assertEquals(m6, entries.get(0));
		
		entries = journal.getEntriesAfter(t2, 0);
		assertTrue(entries.isEmpty());
		
		entries = journal.getEntriesAfter(t1, 5);
		assertEquals(3, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		assertEquals(m3, entries.get(2));
		
		entries = journal.getEntriesAfter(t1, 2);
		assertEquals(2, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		
		entries = journal.getEntriesAfter(beforeAll, 10);
		assertEquals(5, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		assertEquals(m3, entries.get(2));
		assertEquals(m2, entries.get(3));
		assertEquals(m1, entries.get(4));
		
//		System.out.println("here");
		entries = journal.getEntriesAfter(beforeAll, 2);
		assertEquals(2, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		
		entries = journal.getEntriesAfter(afterAll, 5);
		assertTrue(entries.isEmpty());
	}
	
	@Test
	void testEntriesBefore() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		
		LocalDateTime beforeAll = LocalDateTime.now();
		wait(50);
		int id1 = journal.makeEntry("first", null);
		wait(50);
		int id2 = journal.makeEntry("second", null);
		wait(50);
		LocalDateTime t1 = LocalDateTime.now();
		wait(50);
		int id3 = journal.makeEntry("third", null);
		wait(50);
		int id4 = journal.makeEntry("fourth", null);
		wait(50);
		LocalDateTime t2 = LocalDateTime.now();
		wait(50);
		int id5 = journal.makeEntry("fifth", null);
		wait(50);
		int id6 = journal.makeEntry("sixth", null);
		wait(50);
		LocalDateTime afterAll = LocalDateTime.now();
		
		JournalEntry m1 = journal.getEntryByID(id1);
		JournalEntry m2 = journal.getEntryByID(id2);
		JournalEntry m3 = journal.getEntryByID(id3);
		JournalEntry m4 = journal.getEntryByID(id4);
		JournalEntry m5 = journal.getEntryByID(id5);
		JournalEntry m6 = journal.getEntryByID(id6);
		
		List<JournalEntry> entries = journal.getEntriesBefore(m4.timestamp, 10);
		assertEquals(3, entries.size());
		assertEquals(m3, entries.get(0));
		assertEquals(m2, entries.get(1));
		assertEquals(m1, entries.get(2));
		
		journal.deleteEntry(m3);
		entries = journal.getEntriesBefore(m5.timestamp, 10);
		assertEquals(3, entries.size());
		assertEquals(m4, entries.get(0));
		assertEquals(m2, entries.get(1));
		assertEquals(m1, entries.get(2));
		
		entries = journal.getEntriesBefore(m5.timestamp, 2);
		assertEquals(2, entries.size());
		assertEquals(m4, entries.get(0));
		assertEquals(m2, entries.get(1));
		
		entries = journal.getEntriesBefore(t1, 4);
		assertEquals(2, entries.size());
		assertEquals(m2, entries.get(0));
		assertEquals(m1, entries.get(1));
		
		entries = journal.getEntriesBefore(t1, 1);
		assertEquals(1, entries.size());
		assertEquals(m2, entries.get(0));

		entries = journal.getEntriesBefore(beforeAll, 5);
		assertTrue(entries.isEmpty());
		entries = journal.getEntriesBefore(t2, 0);
		assertTrue(entries.isEmpty());

//		System.out.println("here");
		entries = journal.getEntriesBefore(afterAll, 2);
		assertEquals(2, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));

		entries = journal.getEntriesBefore(afterAll, 10);
		assertEquals(5, entries.size());
		assertEquals(m6, entries.get(0));
		assertEquals(m5, entries.get(1));
		assertEquals(m4, entries.get(2));
		assertEquals(m2, entries.get(3));
		assertEquals(m1, entries.get(4));
	}
	
	@Test
	void testSearch() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		assertTrue(journal.search("fish").isEmpty());
		assertNull(journal.search(null));
		
		int id1 = journal.makeEntry("stick", "fishsticks", null);
		int id2 = journal.makeEntry("stack", "fish-stacks", null);
		int id3 = journal.makeEntry("hate", "i hate fish", null);
		int id4 = journal.makeEntry("i hate f-sh", "how many times can i tell you i hate f-sh", null);
		int id5 = journal.makeEntry("sure", "fish-sure", null);
		int id6 = journal.makeEntry("five", "five", null);
		
		JournalEntry m1 = journal.getEntryByID(id1);
		JournalEntry m2 = journal.getEntryByID(id2);
		JournalEntry m3 = journal.getEntryByID(id3);
		JournalEntry m4 = journal.getEntryByID(id4);
		JournalEntry m5 = journal.getEntryByID(id5);
		JournalEntry m6 = journal.getEntryByID(id6);
		
		List<JournalEntry> matches = journal.search("fish");
		assertEquals(4, matches.size());
		assertEquals(m5, matches.get(0));
		assertEquals(m3, matches.get(1));
		assertEquals(m2, matches.get(2));
		assertEquals(m1, matches.get(3));
		
		matches = journal.search("-");
		assertEquals(3, matches.size());
		assertEquals(m5, matches.get(0));
		assertEquals(m4, matches.get(1));
		assertEquals(m2, matches.get(2));
		
		matches = journal.search(" ");
		assertEquals(2, matches.size());
		assertEquals(m4, matches.get(0));
		assertEquals(m3, matches.get(1));
	}
}
