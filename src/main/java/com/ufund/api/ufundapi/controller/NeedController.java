package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

/**
 * Handles the REST API requests for the Hero resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST API
 * method handler to the Spring framework
 * 
 * @author SWEN Faculty
 */

@RestController
@RequestMapping("needs")
public class NeedController {
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    private NeedDAO needDao;

    /**
     * Creates a REST API controller to reponds to requests
     * 
     * @param needDAO The {@link NeedDAO Hero Data Access Object} to perform CRUD operations
     * <br>
     * This dependency is injected by the Spring Framework
     */
    public NeedController(NeedDAO needDAO) {
        this.needDao = needDAO;
    }

    /**
     * Responds to the GET request for a {@linkplain Need hero} for the given id
     * 
     * @param id The id used to locate the {@link Need hero}
     * 
     * @return ResponseEntity with {@link Need hero} object and HTTP status of OK if found<br>
     * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<Need> getNeed(@PathVariable int id) {
        LOG.info("GET /needs/" + id);
        try {
            Need need = needDao.getNeed(id);
            if (need != null) {return new ResponseEntity<>(need,HttpStatus.OK);}
            else {return new ResponseEntity<>(HttpStatus.NOT_FOUND);}    
        }
        catch(IOException error) {
            LOG.log(Level.SEVERE,error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Responds to the GET request for all {@linkplain Need heroes}
     * 
     * @return ResponseEntity with array of {@link Need hero} objects (may be empty) and
     * HTTP status of OK<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @GetMapping("")
    public ResponseEntity<Need[]> getNeeds() {
        LOG.info("GET /needs");
        try {
            Need[] need = needDao.getNeeds();
            return new ResponseEntity<>(need, HttpStatus.OK);
        } catch (IOException error) {
            LOG.log(Level.SEVERE, error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Responds to the GET request for all {@linkplain Need heroes} whose name contains
     * the text in name
     * 
     * @param name The name parameter which contains the text used to find the {@link Need heroes}
     * 
     * @return ResponseEntity with array of {@link Need hero} objects (may be empty) and
     * HTTP status of OK<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     * <p>
     * Example: Find all heroes that contain the text "ma"
     * GET http://localhost:8080/heroes/?name=ma
     */
    @GetMapping("/")
    public ResponseEntity<Need[]> searchNeed(@RequestParam(required = false) String name, @RequestParam(required = false) String type) {
        LOG.info("GET /need/?name=" + name + "&type=" + type);
        try {
            Need[] needs;
            if(name != null && type != null) {
                needs = needDao.findNeedsByNameAndType(name, type);
            } else if (name != null) {
                needs = needDao.findNeedsByName(name);
            } else {
                needs = needDao.findNeedsByType(type);
            }
            return new ResponseEntity<>(needs, HttpStatus.OK);
        } catch (IOException error) {
            LOG.log(Level.SEVERE, error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a {@linkplain Need hero} with the provided hero object
     * 
     * @param need - The {@link Need hero} to create
     * 
     * @return ResponseEntity with created {@link Need hero} object and HTTP status of CREATED<br>
     * ResponseEntity with HTTP status of CONFLICT if {@link Need hero} object already exists<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @PostMapping("")
    public ResponseEntity<Need> createNeed(@RequestBody Need need) {
        LOG.info("POST /need " + need);
        try {
            Need createdNeed = needDao.createNeed(need);
            if (createdNeed != null) { return new ResponseEntity<>(createdNeed, HttpStatus.CREATED); } 
            else { return new ResponseEntity<>(HttpStatus.CONFLICT); }
        } catch (IOException error) {
            LOG.log(Level.SEVERE, error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates the {@linkplain Need hero} with the provided {@linkplain Need hero} object, if it exists
     * 
     * @param need The {@link Need hero} to update
     * 
     * @return ResponseEntity with updated {@link Need hero} object and HTTP status of OK if updated<br>
     * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @PutMapping("")
    public ResponseEntity<Need> updateNeed(@RequestBody Need need) {
        LOG.info("PUT /needs " + need);
        try {
            Need updatedNeed = needDao.updateNeed(need);
            if (updatedNeed != null) { return new ResponseEntity<>(updatedNeed, HttpStatus.OK); } 
            else { return new ResponseEntity<>(HttpStatus.NOT_FOUND); }
        } catch (IOException error) {
            LOG.log(Level.SEVERE, error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a {@linkplain Need hero} with the given id
     * 
     * @param id The id of the {@link Need hero} to deleted
     * 
     * @return ResponseEntity HTTP status of OK if deleted<br>
     * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Need> deleteNeed(@PathVariable int id) {
        LOG.info("DELETE /heroes/" + id);
        try {
            boolean deleted = needDao.deleteNeed(id);
            if (deleted) { return new ResponseEntity<>(HttpStatus.OK); } 
            else { return new ResponseEntity<>(HttpStatus.NOT_FOUND); }
        } catch (IOException error) {
            LOG.log(Level.SEVERE, error.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
