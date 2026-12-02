package edu.monmouth.owner;
//Joe Wheiler s1409757 Nov 23 FA26

import java.util.Objects;

public class Owner {
	
	private String name;
	private int yearOfBirth;
	
	public Owner (String name, int yearOfBirth) throws OwnerException {
		super();
		this.setName(name);
		this.setYearOfBirth(yearOfBirth);
	}

	public String getName() {
		return name;
	}

	public void setName (String name) throws OwnerException {
		if (name.equals(null)) throw new OwnerException("Name is null");
		this.name = name;
	}

	public int getYearOfBirth() {
		return yearOfBirth;
	}

	public void setYearOfBirth(int yearOfBirth) throws OwnerException {
		if (yearOfBirth < OwnerConstants.MINYEAROFBIRTH) throw new OwnerException("Minimum year of birth exceeded");
		this.yearOfBirth = yearOfBirth;
	}

	@Override
	public int hashCode() {
		return name.hashCode() * yearOfBirth * 31;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Owner other = (Owner) obj;
		return Objects.equals(name, other.name) && yearOfBirth == other.yearOfBirth;
	}

	@Override
	public String toString() {
		return "Owner [name=" + name + ", yearOfBirth=" + yearOfBirth + "]";
	}
	
}