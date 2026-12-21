package core;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import data.FrontEntry;
import data.FrontStatus;
import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;
import edu.ncsu.csc316.dsa.map.Map;

import java.awt.Color;
import java.time.LocalDateTime;

public class Alter {
	private String systemID;
	private String alterID;
	private String firstName;
	private String lastName;
	private int age;
	private List<String> roles;
	private List<String> pronouns;
	private String extraData;
	private Map<String, String> images;
	private Color color;
	private Map<String, String> extraFields;
	private boolean deleted;
	private boolean archived;
	private List<FrontEntry> frontHistory;
	private Journal journal;
	private FrontStatus status = FrontStatus.NONE;

	public Alter(String systemID, String alterID) {
		this(systemID, alterID, "", "", 0, new ArrayList<String>(), new ArrayList<String>(), "", new SeparateChainingHashMap<String, String>(),
				new Color(0, 0, 0), new SeparateChainingHashMap<String, String>(), false, false, new ArrayList<FrontEntry>(), new Journal(), FrontStatus.NONE);
	}

	public Alter(String systemID, String alterID, String firstName, String lastName, int age,
					List<String> roles, List<String> pronouns, String extraData, Map<String, String> images,
					Color color, Map<String, String> extraFields, boolean deleted, boolean archived,
					List<FrontEntry> frontHistory, Journal journal, FrontStatus status) {
		setSystemID(systemID);
		setAlterID(alterID);
		setFirst(firstName);
		setLast(lastName);
		setAge(age);
		setRoles(roles);
		setPronouns(pronouns);
		setExtraData(extraData);
		setImages(images);
		setColor(color);
		setExtraFields(extraFields);
		setDeleted(deleted);
		setArchived(archived);
		setFrontHistory(frontHistory);
		this.journal = journal;
		this.journal.setAlter(this);
		this.status = status;
	}
	
	public FrontStatus getStatus() {
		return status;
	}

	public void setStatus(FrontStatus status) {
		this.status = status;
	}
	
	public void addFrontTime(Date start, Date end) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public boolean removeFrontHistoryEntry(Date startDate) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}
	
	public String getSystemid() {
		return systemID;
	}

	public void setSystemID(String systemid) {
		this.systemID = systemid;
	}

	public String getAlterid() {
		return alterID;
	}

	public void setAlterID(String alterid) {
		this.alterID = alterid;
	}

	public String getFname() {
		return firstName;
	}

	public void setFirst(String fname) {
		this.firstName = fname;
	}

	public String getLname() {
		return lastName;
	}

	public void setLast(String lname) {
		this.lastName = lname;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public List<String> getPronouns() {
		return pronouns;
	}

	public void setPronouns(List<String> pronouns) {
		this.pronouns = pronouns;
	}

	public String getExtraData() {
		return extraData;
	}

	public void setExtraData(String extraData) {
		this.extraData = extraData;
	}

	public Map<String, String> getImgpaths() {
		return images;
	}

	public void setImages(Map<String, String> imgpaths) {
		this.images = imgpaths;
	}

	public Color getColor() {
		return color;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public Map<String, String> getExtraFields() {
		return extraFields;
	}

	public void setExtraFields(Map<String, String> extraFields) {
		this.extraFields = extraFields;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public boolean isArchived() {
		return archived;
	}

	public void setArchived(boolean archived) {
		this.archived = archived;
	}

	public List<FrontEntry> getFrontHistory() {
		return frontHistory;
	}

	public void setFrontHistory(List<FrontEntry> frontHistory) {
		this.frontHistory = frontHistory;
	}
}
