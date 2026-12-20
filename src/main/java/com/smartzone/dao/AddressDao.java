package com.smartzone.dao;

import com.smartzone.model.Address;

import java.util.List;

public interface AddressDao extends CrudDao<Address, Long> {
    /** Addresses of one user, the default one first. */
    List<Address> findByUser(long userId);

    /** Removes the "default" mark from every address of the user. */
    void clearDefault(long userId);

    int countByUser(long userId);
}
