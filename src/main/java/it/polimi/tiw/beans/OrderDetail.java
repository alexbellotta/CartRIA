package it.polimi.tiw.beans;

/**
 * Class to store a specific order's details.
 * Order id, product id, product price and quantity.
 * 
 * @author Alessandro Bellotta
 *
 */
public class OrderDetail {
	private int orderId;
	private int productId;
	private double productPrice;
	private int quantity;
	
	public OrderDetail(int orderId, int productId, double productPrice, int quantity) {
		this.orderId = orderId;
		this.productId = productId;
		this.productPrice = productPrice;
		this.quantity = quantity;
	}

	public int getOrderId() {
		return orderId;
	}

	public int getProductId() {
		return productId;
	}

	public double getProductPrice() {
		return productPrice;
	}

	public int getQuantity() {
		return quantity;
	}
}
