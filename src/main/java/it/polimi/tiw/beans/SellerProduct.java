package it.polimi.tiw.beans;

/**
 * Class to store specific info about seller and product.
 * Product id, seller id, discounted price and discount.
 * 
 * @author Alessandro Bellota
 *
 */
public class SellerProduct {
	private int productId;
	private int sellerId;
	private double discountedPrice;
	private double discount;
	
	public SellerProduct(int productId, int sellerId, double discountedPrice, double discount) {
		this.productId = productId;
		this.sellerId = sellerId;
		this.discountedPrice = discountedPrice;
		this.discount = discount;
	}

	public int getProductId() {
		return productId;
	}

	public int getSellerId() {
		return sellerId;
	}

	public double getDiscountedPrice() {
		return discountedPrice;
	}

	public double getDiscount() {
		return discount;
	}
}
