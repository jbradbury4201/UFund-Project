package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Need;

/**
 * Defines the interface for Hero object persistence
 * 
 * @author SWEN Faculty
 */
public interface NeedDAO {
    /**
     * Retrieves all {@linkplain Need heroes}
     * 
     * @return An array of {@link Need hero} objects, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] getNeeds() throws IOException;

    /**
     * Finds all {@linkplain Need heroes} whose name contains the given text
     * 
     * @param containsText The text to match against
     * 
     * @return An array of {@link Need heroes} whose names contains the given text, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] findNeedsByName(String containsText) throws IOException;

    /**
     * Finds all {@linkplain Need heroes} whose type contains the given text
     * 
     * @param containsText The text to match against
     * 
     * @return An array of {@link Need heroes} whose types contains the given text, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] findNeedsByType(String containsText) throws IOException;

    /**
     * Finds all {@linkplain Need heroes} whose name and type contains the given text
     * 
     * @param nameText The name text to match against
     * @param typeText The type text to match against
     * 
     * @return An array of {@link Need heroes} whose names and types contains the given text, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] findNeedsByNameAndType(String nameText, String typeText) throws IOException;

    /**
     * Retrieves a {@linkplain Need hero} with the given id
     * 
     * @param id The id of the {@link Need hero} to get
     * 
     * @return a {@link Need hero} object with the matching id
     * <br>
     * null if no {@link Need hero} with a matching id is found
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need getNeed(int id) throws IOException;

    /**
     * Creates and saves a {@linkplain Need hero}
     * 
     * @param need {@linkplain Need hero} object to be created and saved
     * <br>
     * The id of the hero object is ignored and a new uniqe id is assigned
     *
     * @return new {@link Need hero} if successful, false otherwise 
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need createNeed(Need need) throws IOException;

    /**
     * Updates and saves a {@linkplain Need hero}
     * 
     * @param {@link Need hero} object to be updated and saved
     * 
     * @return updated {@link Need hero} if successful, null if
     * {@link Need hero} could not be found
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    Need updateNeed(Need need) throws IOException;

    /**
     * Deletes a {@linkplain Need hero} with the given id
     * 
     * @param id The id of the {@link Need hero}
     * 
     * @return true if the {@link Need hero} was deleted
     * <br>
     * false if hero with the given id does not exist
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    boolean deleteNeed(int id) throws IOException;
}
