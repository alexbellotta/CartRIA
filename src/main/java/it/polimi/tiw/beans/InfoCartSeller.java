package it.polimi.tiw.beans;
import java.util.List;
import it.polimi.tiw.beans.InfoCartProduct;

/**
 * Class to store info about seller and products sold.
 * Seller id, name and products list.
 * 
 * @see InfoCartProduct
 * @author Alessandro Bellotta
 *
 */
public class InfoCartSeller {
	private Integer sellerId;
	private String sellerName;
	private List<InfoCartProduct> productsList;
	
	public InfoCartSeller(Integer sellerId, String sellerName, List<InfoCartProduct> productsList) {
		this.sellerId = sellerId;
		this.sellerName = sellerName;
		this.productsList = productsList;
	}

	public Integer getSellerId() {
		return sellerId;
	}

	public String getSellerName() {
		return sellerName;
	}

	public List<InfoCartProduct> getProductsList() {
		return productsList;
	}
	
}
