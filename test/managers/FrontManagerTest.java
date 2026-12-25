package managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import core.Alter;
import data.FrontEntry;
import data.FrontStatus;

class FrontManagerTest {
	@Test
	void test() {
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
}
