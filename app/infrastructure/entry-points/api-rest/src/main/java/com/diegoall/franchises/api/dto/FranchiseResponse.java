package com.diegoall.franchises.api.dto;

import com.diegoall.franchises.model.franchise.Franchise;

public record FranchiseResponse(String id, String name) {

    public static FranchiseResponse from(Franchise franchise) {
        return new FranchiseResponse(franchise.id(), franchise.name());
    }
}
