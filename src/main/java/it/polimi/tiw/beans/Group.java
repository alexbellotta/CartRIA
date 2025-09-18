package it.polimi.tiw.beans;

/**
 * Generic record created to store different type of data having a pre defined
 * structure. Purpose of this class is to give an easier way to store 
 * complex data.
 * @author Alessandro Bellotta
 *
 * @param <T> First type of the Object
 * @param <K> Second type of the Object
 */
public record Group<T,K>(T firstItem, K secondItem){

}
