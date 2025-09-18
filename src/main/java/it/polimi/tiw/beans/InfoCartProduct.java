package it.polimi.tiw.beans;

/**
 * Class to store info for the products in the cart.
 * Product id, name, price, quantity, photo.
 * 
 * @author Alessandro Bellotta
 *
 */
public class InfoCartProduct {
	private Integer productId;
	private String productName;
	private Double productPrice;
	private Integer productQuantity;
	private String productPhoto;
	
	public InfoCartProduct(Integer productId, String productName, Double productPrice, Integer productQuantity, String productPhoto) {
		this.productId = productId;
		this.productName = productName;
		this.productPrice = productPrice;
		this.productQuantity = productQuantity;
		this.productPhoto = productPhoto;
	}

	public Integer getProductId() {
		return productId;
	}

	public String getProductName() {
		return productName;
	}

	public Double getProductPrice() {
		return productPrice;
	}

	public Integer getProductQuantity() {
		return productQuantity;
	}
	
	public String getProductPhoto() {
		return productPhoto;
	}
}
