package test.managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import core.Alter;
import managers.GroupManager;

class GroupManagerTest {

	@Test
	void test() {
		GroupManager manager = new GroupManager();
		Alter alter1 = new Alter("abc", "123");
		
		assertTrue(manager.createGroup("family 1"));
		assertFalse(manager.createGroup("family 1"));
		assertFalse(manager.isAlterInGroup(alter1, "family 1"));
		assertFalse(manager.isAlterInGroup(alter1, "family 2"));
		
		assertTrue(manager.addAlterToGroup(alter1, "family 1"));
		assertTrue(manager.isAlterInGroup(alter1, "family 1"));
		assertFalse(manager.isAlterInGroup(alter1, "family 2"));
		
		assertTrue(manager.removeAlterFromGroup(alter1, "family 1"));
		assertFalse(manager.removeAlterFromGroup(alter1, "family 1"));
		assertFalse(manager.isAlterInGroup(alter1, "family 2"));
		assertTrue(manager.groupExists("family 1"));
		assertFalse(manager.groupExists("family 2"));
		assertTrue(manager.getAltersInGroup("family 1").isEmpty());
		
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		
		manager.addAlterToGroup(alter1, "family 1");
		manager.addAlterToGroup(alter2, "family 2");
		manager.addAlterToGroup(alter1, "family 1");
		manager.addAlterToGroup(alter2, "family 2");
		manager.addAlterToGroup(alter3, "family 1");
		manager.addAlterToGroup(alter4, "family 2");
		
		assertTrue(manager.groupExists("family 1"));
		assertTrue(manager.groupExists("family 2"));
		
		assertTrue(manager.isAlterInGroup(alter1, "family 1"));
		assertFalse(manager.isAlterInGroup(alter2, "family 1"));
		assertTrue(manager.isAlterInGroup(alter3, "family 1"));
		assertFalse(manager.isAlterInGroup(alter4, "family 1"));

		assertFalse(manager.isAlterInGroup(alter1, "family 2"));
		assertTrue(manager.isAlterInGroup(alter2, "family 2"));
		assertFalse(manager.isAlterInGroup(alter3, "family 2"));
		assertTrue(manager.isAlterInGroup(alter4, "family 2"));
		
		Map<String, Set<Alter>> roleMap = manager.getGroupsMap();
		assertEquals(2, roleMap.size());
		
		Set<Alter> family1 = manager.getAltersInGroup("family 1");
		Set<Alter> family2 = manager.getAltersInGroup("family 2");
		
		assertTrue(family1.contains(alter1));
		assertFalse(family1.contains(alter2));
		assertTrue(family1.contains(alter3));
		assertFalse(family1.contains(alter4));

		assertFalse(family2.contains(alter1));
		assertTrue(family2.contains(alter2));
		assertFalse(family2.contains(alter3));
		assertTrue(family2.contains(alter4));
		
		Set<String> roles = manager.getUniqueGroups();
		assertEquals(2, roles.size());
		assertTrue(roles.contains("family 2"));
		assertTrue(roles.contains("family 1"));
		
		assertFalse(manager.removeAlterFromGroup(alter4, "family 3"));
		assertFalse(manager.groupExists("family 3"));
		
		assertFalse(manager.removeGroup("family 3"));
		assertTrue(manager.removeGroup("family 2"));
		
		roles = manager.getUniqueGroups();
		assertEquals(1, roles.size());
		assertFalse(roles.contains("family 2"));
		assertTrue(roles.contains("family 1"));

		assertTrue(manager.isAlterInGroup(alter1, "family 1"));
		assertFalse(manager.isAlterInGroup(alter2, "family 1"));
		assertTrue(manager.isAlterInGroup(alter3, "family 1"));
		assertFalse(manager.isAlterInGroup(alter4, "family 1"));

		assertFalse(manager.isAlterInGroup(alter1, "family 2"));
		assertFalse(manager.isAlterInGroup(alter2, "family 2"));
		assertFalse(manager.isAlterInGroup(alter3, "family 2"));
		assertFalse(manager.isAlterInGroup(alter4, "family 2"));
	}
}
