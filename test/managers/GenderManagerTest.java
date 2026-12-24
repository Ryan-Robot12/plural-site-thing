package test.managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import core.Alter;
import managers.GenderManager;

class GenderManagerTest {

	@Test
	void test() {
		GenderManager manager = new GenderManager();
		Alter alter1 = new Alter("abc", "123");
		
		assertTrue(manager.createGender("she/her"));
		assertFalse(manager.createGender("she/her"));
		assertFalse(manager.isAlterInGender(alter1, "she/her"));
		assertFalse(manager.isAlterInGender(alter1, "he/him"));
		
		assertTrue(manager.addAlterToGender(alter1, "she/her"));
		assertTrue(manager.isAlterInGender(alter1, "she/her"));
		assertFalse(manager.isAlterInGender(alter1, "he/him"));
		
		assertTrue(manager.removeAlterFromGender(alter1, "she/her"));
		assertFalse(manager.removeAlterFromGender(alter1, "she/her"));
		assertFalse(manager.isAlterInGender(alter1, "he/him"));
		assertTrue(manager.genderExists("she/her"));
		assertFalse(manager.genderExists("he/him"));
		assertTrue(manager.getAltersInGender("she/her").isEmpty());
		
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		
		manager.addAlterToGender(alter1, "she/her");
		manager.addAlterToGender(alter2, "he/him");
		manager.addAlterToGender(alter1, "she/her");
		manager.addAlterToGender(alter2, "he/him");
		manager.addAlterToGender(alter3, "she/her");
		manager.addAlterToGender(alter4, "he/him");
		
		assertTrue(manager.genderExists("she/her"));
		assertTrue(manager.genderExists("he/him"));
		
		assertTrue(manager.isAlterInGender(alter1, "she/her"));
		assertFalse(manager.isAlterInGender(alter2, "she/her"));
		assertTrue(manager.isAlterInGender(alter3, "she/her"));
		assertFalse(manager.isAlterInGender(alter4, "she/her"));

		assertFalse(manager.isAlterInGender(alter1, "he/him"));
		assertTrue(manager.isAlterInGender(alter2, "he/him"));
		assertFalse(manager.isAlterInGender(alter3, "he/him"));
		assertTrue(manager.isAlterInGender(alter4, "he/him"));
		
		Map<String, Set<Alter>> roleMap = manager.getGendersMap();
		assertEquals(2, roleMap.size());
		
		Set<Alter> family1 = manager.getAltersInGender("she/her");
		Set<Alter> family2 = manager.getAltersInGender("he/him");
		
		assertTrue(family1.contains(alter1));
		assertFalse(family1.contains(alter2));
		assertTrue(family1.contains(alter3));
		assertFalse(family1.contains(alter4));

		assertFalse(family2.contains(alter1));
		assertTrue(family2.contains(alter2));
		assertFalse(family2.contains(alter3));
		assertTrue(family2.contains(alter4));
		
		Set<String> roles = manager.getUniqueGenders();
		assertEquals(2, roles.size());
		assertTrue(roles.contains("he/him"));
		assertTrue(roles.contains("she/her"));
		
		assertFalse(manager.removeAlterFromGender(alter4, "they/them"));
		assertFalse(manager.genderExists("they/them"));
		
		assertFalse(manager.removeGender("they/them"));
		assertTrue(manager.removeGender("he/him"));
		
		roles = manager.getUniqueGenders();
		assertEquals(1, roles.size());
		assertFalse(roles.contains("he/him"));
		assertTrue(roles.contains("she/her"));

		assertTrue(manager.isAlterInGender(alter1, "she/her"));
		assertFalse(manager.isAlterInGender(alter2, "she/her"));
		assertTrue(manager.isAlterInGender(alter3, "she/her"));
		assertFalse(manager.isAlterInGender(alter4, "she/her"));

		assertFalse(manager.isAlterInGender(alter1, "he/him"));
		assertFalse(manager.isAlterInGender(alter2, "he/him"));
		assertFalse(manager.isAlterInGender(alter3, "he/him"));
		assertFalse(manager.isAlterInGender(alter4, "he/him"));
	}
}
