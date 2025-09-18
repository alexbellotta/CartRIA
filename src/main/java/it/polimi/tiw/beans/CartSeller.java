package it.polimi.tiw.beans;
import java.util.List;

/**
 * Class used to store seller id and 
 * the products list.
 * 
 * @see CartProduct
 * @author Alessandro Bellotta
 */
public class CartSeller {
	private Integer sellerId;
	private List<CartProduct> productsList;
	
	/**
	 * Constructor for the class CartSeller.
	 * 
	 * @param sellerId Seller's unique id.
	 * @param productsList List of CartProduct
	 * @see CartProduct
	 */
	public CartSeller(Integer sellerId, List<CartProduct> productsList) {
		this.sellerId = sellerId;
		this.productsList = productsList;
	}

	public Integer getSellerId() {
		return sellerId;
	}

	public List<CartProduct> getProductsList() {
		return productsList;
	}
}
