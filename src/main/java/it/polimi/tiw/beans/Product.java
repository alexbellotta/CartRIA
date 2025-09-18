package it.polimi.tiw.beans;

/**
 * Bean for the Product informations.
 * A products has id, name, description, photo, category.
 * 
 * @author Alessandro Bellotta
 *
 */
public class Product {
	private int id;
	private String name;
	private String description;
	private String photo;
	private String category;
	
	public Product(int id, String name, String description, String photo, String category) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.photo = photo;
		this.category = category;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getPhoto() {
		return photo;
	}

	public String getCategory() {
		return category;
	}
}
