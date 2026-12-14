package com.nexbank.customer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage")
public class StorageProperties {

    private String kycDir = "./kyc-files";

    public String getKycDir() {
        return kycDir;
    }

    public void setKycDir(String kycDir) {
        this.kycDir = kycDir;
    }
}
