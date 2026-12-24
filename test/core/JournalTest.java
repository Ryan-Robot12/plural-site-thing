package test.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import core.Alter;
import core.Chat;
import core.Journal;
import data.ChatMessage;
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
		
		int id1 = journal.makeEntry("first entry");
		assertEquals(1, journal.numEntries());
		
		wait(100);
		int id2 = journal.makeEntry("second entry");
		assertEquals(2, journal.numEntries());
		
		wait(100);
		int id3 = journal.makeEntry("third entry");
		assertEquals(3, journal.numEntries());
		
		System.out.println(journal.getEntryByID(id1));
		
		assertEquals("first entry", journal.getEntryByID(id1).getContent());
		assertEquals("second entry", journal.getEntryByID(id2).getContent());
		assertEquals("third entry", journal.getEntryByID(id3).getContent());
	}
	
	@Test
	void testRecentMessages() {
		Alter alter = new Alter("abc", "123");
		Journal journal = new Journal(alter, 0);
		assertEquals(0, journal.getID());
		assertEquals(alter, journal.getAlter());
		assertFalse(journal.isArchived());
		assertFalse(journal.isDeleted());
		
		int id1 = journal.makeEntry("first", null);
		int id2 = journal.makeEntry("second", null);
		int id3 = journal.makeEntry("third", null);
		int id4 = journal.makeEntry("fourth", null);
		int id5 = journal.makeEntry("fifth", null);
		int id6 = journal.makeEntry("sixth", null);
		
		List<JournalEntry> recents = journal.getLatestEntries(8);
		assertEquals(6, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("third", recents.get(3).getContent());
		assertEquals("second", recents.get(4).getContent());
		assertEquals("first", recents.get(5).getContent());
		
		journal.deleteEntry(id3);
		
		recents = journal.getLatestEntries(8);
		assertEquals(5, recents.size());
		
		assertEquals("sixth", recents.get(0).getContent());
		assertEquals("fifth", recents.get(1).getContent());
		assertEquals("fourth", recents.get(2).getContent());
		assertEquals("second", recents.get(3).getContent());
		assertEquals("first", recents.get(4).getContent());
	}
}
