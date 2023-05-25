package edu.internet2.tier.shibboleth.admin.ui.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.internet2.tier.shibboleth.admin.ui.beacon.BeaconDetail;
import lombok.SneakyThrows;
import org.springframework.boot.actuate.info.InfoEndpoint;

import java.util.Map;

public class BeaconDataServiceImpl implements IBeaconDataService {
    private ObjectMapper mapper;
    private String productName;
    private String version;

    public BeaconDataServiceImpl(String productName, InfoEndpoint info) {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // skip any null values

        this.productName = productName;
        version = info.info().get("build") == null ? "unknown" : ((Map)info.info().get("build")).get("version").toString();
    }

    @Override
    @SneakyThrows
    public String getBeaconData() throws JsonProcessingException {
        BeaconDetail detail = new BeaconDetail();
        detail.setTbProduct(productName);
        detail.setTbProductVersion(version);
        return mapper.writeValueAsString(detail);
    }
}