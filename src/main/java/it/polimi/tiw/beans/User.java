package it.polimi.tiw.beans;

/**
 * Class to store basics User info.
 * Email, name, surname, address.
 * 
 * @author Alessandro Bellotta
 *
 */
public class User {
	private String email;
	private String name;
	private String surname;
	private String address;
	
	public User(String email, String name, String surname, String address) {
		this.email = email;
		this.name = name;
		this.surname = surname;
		this.address = address;
	}

	public String getEmail() {
		return email;
	}

	public String getName() {
		return name;
	}

	public String getSurname() {
		return surname;
	}

	public String getAddress() {
		return address;
	}
}
