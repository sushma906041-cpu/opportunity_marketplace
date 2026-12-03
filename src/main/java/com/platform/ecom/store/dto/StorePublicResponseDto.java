package main.java.com.platform.ecom.store.dto;

public record StorePublicResponseDto (
//this is specillay for independednt frotned
    String storeKey,
    String name,
    String slug,
    String domain
)
{}
