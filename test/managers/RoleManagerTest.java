package test.managers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import core.Alter;
import managers.RoleManager;

class RoleManagerTest {

	@Test
	void test() {
		RoleManager manager = new RoleManager();
		Alter alter1 = new Alter("abc", "123");
		
		assertTrue(manager.addRole("gatekeeper"));
		assertFalse(manager.addRole("gatekeeper"));
		assertFalse(manager.isAlterInRole(alter1, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter1, "protector"));
		
		assertTrue(manager.addAlterToRole(alter1, "gatekeeper"));
		assertTrue(manager.isAlterInRole(alter1, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter1, "protector"));
		
		assertTrue(manager.removeAlterFromRole(alter1, "gatekeeper"));
		assertFalse(manager.removeAlterFromRole(alter1, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter1, "protector"));
		assertTrue(manager.roleExists("gatekeeper"));
		assertFalse(manager.roleExists("protector"));
		assertTrue(manager.getAltersInRole("gatekeeper").isEmpty());
		
		Alter alter2 = new Alter("def", "456");
		Alter alter3 = new Alter("ghi", "789");
		Alter alter4 = new Alter("jkl", "012");
		
		manager.addAlterToRole(alter1, "gatekeeper");
		manager.addAlterToRole(alter2, "protector");
		manager.addAlterToRole(alter1, "gatekeeper");
		manager.addAlterToRole(alter2, "protector");
		manager.addAlterToRole(alter3, "gatekeeper");
		manager.addAlterToRole(alter4, "protector");
		
		assertTrue(manager.roleExists("gatekeeper"));
		assertTrue(manager.roleExists("protector"));
		
		assertTrue(manager.isAlterInRole(alter1, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter2, "gatekeeper"));
		assertTrue(manager.isAlterInRole(alter3, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter4, "gatekeeper"));

		assertFalse(manager.isAlterInRole(alter1, "protector"));
		assertTrue(manager.isAlterInRole(alter2, "protector"));
		assertFalse(manager.isAlterInRole(alter3, "protector"));
		assertTrue(manager.isAlterInRole(alter4, "protector"));
		
		Map<String, Set<Alter>> roleMap = manager.getRolesMap();
		assertEquals(2, roleMap.size());
		
		Set<Alter> gatekeepers = manager.getAltersInRole("gatekeeper");
		Set<Alter> protectors = manager.getAltersInRole("protector");
		
		assertTrue(gatekeepers.contains(alter1));
		assertFalse(gatekeepers.contains(alter2));
		assertTrue(gatekeepers.contains(alter3));
		assertFalse(gatekeepers.contains(alter4));

		assertFalse(protectors.contains(alter1));
		assertTrue(protectors.contains(alter2));
		assertFalse(protectors.contains(alter3));
		assertTrue(protectors.contains(alter4));
		
		Set<String> roles = manager.getUniqueRoles();
		assertEquals(2, roles.size());
		assertTrue(roles.contains("protector"));
		assertTrue(roles.contains("gatekeeper"));
		
		assertFalse(manager.removeAlterFromRole(alter4, "boundary enforcer"));
		assertFalse(manager.roleExists("boundary enforcer"));
		
		assertFalse(manager.removeRole("boundary enforcer"));
		assertTrue(manager.removeRole("protector"));
		
		roles = manager.getUniqueRoles();
		assertEquals(1, roles.size());
		assertFalse(roles.contains("protector"));
		assertTrue(roles.contains("gatekeeper"));

		assertTrue(manager.isAlterInRole(alter1, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter2, "gatekeeper"));
		assertTrue(manager.isAlterInRole(alter3, "gatekeeper"));
		assertFalse(manager.isAlterInRole(alter4, "gatekeeper"));

		assertFalse(manager.isAlterInRole(alter1, "protector"));
		assertFalse(manager.isAlterInRole(alter2, "protector"));
		assertFalse(manager.isAlterInRole(alter3, "protector"));
		assertFalse(manager.isAlterInRole(alter4, "protector"));
	}
}
