package managers;

import java.util.Map;
import java.util.HashMap;

import core.Alter;
import io.IO;

public class SystemManager {
	private HashMap<String, HashMap<String, Alter>> systems;
	private String filepath;

	public SystemManager(String filepath) {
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
}
