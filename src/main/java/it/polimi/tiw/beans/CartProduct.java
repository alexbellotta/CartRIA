package it.polimi.tiw.beans;

/**
 * Class to store product id and the
 * quantity in the cart.
 * 
 * @author Alessandro Bellotta
 *
 */
public class CartProduct {
	private Integer productId;
	private Integer quantity;
	
	public CartProduct(Integer productId, Integer quantity) {
		this.productId = productId;
		this.quantity = quantity;
	}

	public Integer getProductId() {
		return productId;
	}

	public Integer getQuantity() {
		return quantity;
	}
}
