package managers;

import java.util.Map;
import java.util.HashMap;

import core.Alter;
import io.IO;

public class AlterManager {
	private HashMap<String, HashMap<String, Alter>> systems;
	private String filepath;

	public AlterManager(String filepath) {
//		systems = IO.loadJsonData(filepath);
		this.filepath = filepath;
	}
	
	public void cleanMemoryUsage() {
		// TODO: dump stuff here
	}
	
	public void reloadMaps() {
		// TODO: reload
	}

	public boolean saveAlters(String filepath) {
		if (filepath != this.filepath) {
			this.filepath = filepath;
		}
		return IO.saveJsonData(filepath, systems);
	}

	public boolean addAlter(Alter alter, boolean isnew) {
		HashMap<String, Alter> system = systems.get(alter.getSystemid());
		if (system == null) {
			HashMap<String, Alter> tmp = new HashMap<String, Alter>();
			tmp.put(alter.getAlterid(), alter);
			systems.put(alter.getSystemid(), tmp);
		} else {
			system.put(alter.getAlterid(), alter);
		}
		if (isnew) {
			return this.saveAlters(this.filepath);
		}
		return true;
	}

	public boolean addAlter(Alter alter) {
		HashMap<String, Alter> system = systems.get(alter.getSystemid());
		if (system == null) {
			HashMap<String, Alter> tmp = new HashMap<String, Alter>();
			tmp.put(alter.getAlterid(), alter);
			systems.put(alter.getSystemid(), tmp);
		} else {
			system.put(alter.getAlterid(), alter);
		}
		return this.saveAlters(this.filepath);
	}

	public boolean removeAlter(String systemid, String alterid) {
		HashMap<String, Alter> system = systems.get(systemid);
		if (system == null) {
			return false;
		}
		system.remove(alterid);
		return this.saveAlters(this.filepath);
	}

	public Alter findAlterById(String systemid, String alterid) {
		HashMap<String, Alter> system = systems.get(systemid);
		if (system == null) {
			return null;
		}
		return system.get(alterid);
	}
}
