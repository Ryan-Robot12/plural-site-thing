package pluralsite.data;

import java.io.*;
import java.util.*;
import java.awt.Color;

public class Alter {

	public String getSystemid() {
		return systemid;
	}

	public void setSystemid(String systemid) {
		this.systemid = systemid;
	}

	public String getAlterid() {
		return alterid;
	}

	public void setAlterid(String alterid) {
		this.alterid = alterid;
	}

	public String getFname() {
		return fname;
	}

	public void setFname(String fname) {
		this.fname = fname;
	}

	public String getLname() {
		return lname;
	}

	public void setLname(String lname) {
		this.lname = lname;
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
		return imgpaths;
	}

	public void setImgpaths(Map<String, String> imgpaths) {
		this.imgpaths = imgpaths;
	}

	public String getPrefix() {
		return prefix;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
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

	public Map<Date, Date> getFrontHistory() {
		return frontHistory;
	}

	public void setFrontHistory(Map<Date, Date> frontHistory) {
		this.frontHistory = frontHistory;
	}

	String systemid;
	String alterid;
	String fname;
	String lname;
	int age;
	List<String> roles;
	List<String> pronouns;
	String extraData;
	Map<String, String> imgpaths;
	String prefix;
	private Color color;
	private Map<String, String> extraFields;
	private boolean deleted;
	private boolean archived;
	private Map<Date, Date> frontHistory;

	public Alter(String systemid, String alterid, String fname, String lname, int age, List<String> roles, List<String> genders, String extraData, Map<String, String> imgpaths, String prefix) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public Map<String, String> to_json() {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}
	
	public void addFrontTime(Date start, Date end) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

	public boolean removeFrontHistoryEntry(Date startDate) {
		throw new UnsupportedOperationException("The method is not implemented yet.");
	}

}
