package com.smartzone.service;

import com.smartzone.dao.AddressDao;
import com.smartzone.exception.NotFoundException;
import com.smartzone.exception.OperationNotAllowedException;
import com.smartzone.exception.ValidationException;
import com.smartzone.model.Address;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Saved delivery addresses. A customer can only see and change his own addresses. */
@Service
public class AddressService {
    public static final int MAX_ADDRESSES = 5;

    private final AddressDao addressDao;
    private final UserService userService;

    public AddressService(AddressDao addressDao, UserService userService) {
        this.addressDao = addressDao;
        this.userService = userService;
    }

    public List<Address> list(String username) {
        return addressDao.findByUser(userService.getByUsername(username).getId());
    }

    public Optional<Address> defaultAddress(String username) {
        return list(username).stream().filter(Address::isDefaultAddress).findFirst();
    }

    /** The first address becomes the default one automatically. */
    @Transactional
    public Address add(String username, Address address) {
        long userId = userService.getByUsername(username).getId();
        Map<String, String> errors = new LinkedHashMap<>();
        if (address.getTitle() == null || address.getTitle().isBlank() || address.getTitle().length() > 40) {
            errors.put("title", "error.address.title");
        }
        if (address.getCity() == null || address.getCity().length() < 2 || address.getCity().length() > 80) {
            errors.put("city", "error.city");
        }
        if (address.getStreet() == null || address.getStreet().length() < 3 || address.getStreet().length() > 160) {
            errors.put("street", "error.street");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        int count = addressDao.countByUser(userId);
        if (count >= MAX_ADDRESSES) {
            throw new OperationNotAllowedException("error.address.limit");
        }
        if (count == 0 || address.isDefaultAddress()) {
            addressDao.clearDefault(userId);
            address.setDefaultAddress(true);
        }
        address.setId(null);
        address.setUserId(userId);
        return addressDao.save(address);
    }

    @Transactional
    public void makeDefault(String username, long addressId) {
        Address address = own(username, addressId);
        addressDao.clearDefault(address.getUserId());
        address.setDefaultAddress(true);
        addressDao.save(address);
    }

    /** Deleting the default address makes the next one the default. */
    @Transactional
    public void delete(String username, long addressId) {
        Address address = own(username, addressId);
        addressDao.deleteById(addressId);
        if (address.isDefaultAddress()) {
            addressDao.findByUser(address.getUserId()).stream().findFirst().ifPresent(next -> {
                next.setDefaultAddress(true);
                addressDao.save(next);
            });
        }
    }

    /** Someone else's address is reported as "not found", so ids of other customers reveal nothing. */
    private Address own(String username, long addressId) {
        long userId = userService.getByUsername(username).getId();
        return addressDao.findById(addressId)
                .filter(a -> a.getUserId() == userId)
                .orElseThrow(() -> new NotFoundException("Address not found"));
    }
}
