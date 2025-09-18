package it.polimi.tiw.beans;

/**
 * Class to store shipment policy basic info.
 * Id, seller id, min, max, price.
 * 
 * @author Alessandro Bellotta
 *
 */
public class ShipmentPolicy {
	private int id;
	private int sellerId;
	private int min;
	private Integer max;
	private double price;
	
	public ShipmentPolicy(int id, int sellerId, int min, Integer max, double price) {
		this.id = id;
		this.sellerId = sellerId;
		this.min = min;
		this.max = max;
		this.price = price;
	}

	public int getId() {
		return id;
	}

	public int getSellerId() {
		return sellerId;
	}

	public int getMin() {
		return min;
	}

	public Integer getMax() {
		return max;
	}

	public double getPrice() {
		return price;
	}
}
