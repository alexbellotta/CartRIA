package it.polimi.tiw.beans;
import java.util.List;

/**
 * Class to store basic seller's info.
 * Id, name, rating, free shipping, shipment policy.
 * 
 * @see ShipmentPolicy
 * @author Alessandro Bellotta
 *
 */
public class Seller {
	private int id;
	private String name;
	private double rating;
	private Double freeShipping;
	private List<ShipmentPolicy> shipmentPolicy;
	
	public Seller(int id, String name, double rating, Double freeShipping, List<ShipmentPolicy> shipmentPolicy) {
		this.id = id;
		this.name = name;
		this.rating = rating;
		this.freeShipping = freeShipping;
		this.shipmentPolicy = shipmentPolicy;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public double getRating() {
		return rating;
	}

	public Double getFreeShipping() {
		return freeShipping;
	}

	public List<ShipmentPolicy> getShipmentPolicy() {
		return shipmentPolicy;
	}
}
