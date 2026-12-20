package pluralsite.managers;

import java.io.*;
import java.util.*;

import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;
import pluralsite.data.Alter;
import pluralsite.io.IO;

public class AlterManager {
	private SeparateChainingHashMap<String, SeparateChainingHashMap<String, Alter>> systems;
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
		SeparateChainingHashMap<String, Alter> system = systems.get(alter.getSystemid());
		if (system == null) {
			SeparateChainingHashMap<String, Alter> tmp = new SeparateChainingHashMap<String, Alter>();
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
		SeparateChainingHashMap<String, Alter> system = systems.get(alter.getSystemid());
		if (system == null) {
			SeparateChainingHashMap<String, Alter> tmp = new SeparateChainingHashMap<String, Alter>();
			tmp.put(alter.getAlterid(), alter);
			systems.put(alter.getSystemid(), tmp);
		} else {
			system.put(alter.getAlterid(), alter);
		}
		return this.saveAlters(this.filepath);
	}

	public boolean removeAlter(String systemid, String alterid) {
		SeparateChainingHashMap<String, Alter> system = systems.get(systemid);
		if (system == null) {
			return false;
		}
		system.remove(alterid);
		return this.saveAlters(this.filepath);
	}

	public Alter findAlterById(String systemid, String alterid) {
		SeparateChainingHashMap<String, Alter> system = systems.get(systemid);
		if (system == null) {
			return null;
		}
		return system.get(alterid);
	}
}
