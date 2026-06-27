package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;

/**
 * Service interface defining the contract for processing BFHL requests.
 * Separates business logic from the controller layer.
 */
public interface BfhlService {

    /**
     * Processes the input data array and returns a fully populated response.
     *
     * @param request the incoming request containing the data array
     * @return BfhlResponse with categorised and computed fields
     */
    BfhlResponse processData(BfhlRequest request);
}
