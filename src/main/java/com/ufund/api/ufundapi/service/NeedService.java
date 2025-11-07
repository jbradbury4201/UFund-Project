package com.ufund.api.ufundapi.service;

import java.io.IOException;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

@Service
public class NeedService {
    private final NeedDAO needDAO;

    public NeedService(NeedDAO needDAO) {
        this.needDAO = needDAO;
    }

    /**
     * Retrieves all needs from the data source.
     *
     * @return An array of Need objects.
     * @throws IOException If an I/O error occurs during data retrieval.
     */
    public Need[] getAllNeeds() throws IOException {
        return needDAO.getNeeds();
    }

    /**
     * Retrieves a Need by its unique identifier.
     *
     * @param id The unique identifier of the Need.
     * @return The Need object if found, otherwise null.
     * @throws IOException If an I/O error occurs during data retrieval.
     */
    public Need getNeedById(int id) throws IOException {
        return needDAO.getNeed(id);
    }

    /**
     * Finds needs whose names contain the specified text.
     *
     * @param containsText The text to search for within need names.
     * @return An array of Need objects that match the search criteria.
     * @throws IOException If an I/O error occurs during data retrieval.
     */
    public Need[] findNeeds(String containsText) throws IOException {
        return needDAO.findNeedsByName(containsText);
    }

    /**
     * Creates a new Need in the data source.
     *
     * @param need The Need object to be created.
     * @return The newly created Need object.
     * @throws IOException If an I/O error occurs during data creation.
     */
    public Need createNeed(Need need) throws IOException {
        return needDAO.createNeed(need);
    }

    /**
     * Updates an existing Need in the data source.
     *
     * @param need The Need object with updated information.
     * @return The updated Need object.
     * @throws IOException If an I/O error occurs during data update.
     */
    public Need updateNeed(Need need) throws IOException {
        return needDAO.updateNeed(need);
    }

    
    public boolean deleteNeed(int id) throws IOException {
        return needDAO.deleteNeed(id);
    }
}

