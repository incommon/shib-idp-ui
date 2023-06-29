package edu.internet2.tier.shibboleth.admin.ui.service.beacon;

import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
public class BeaconDetail {
    private String msgType = "TIERBEACON";
    private String msgName = "TIER";
    private String msgVersion = "1.0";

    private String tbProduct;
    private String tbProductVersion;
    private String tbTIERRelease;
    private String tbMaintainer = "Unicon";

    private ShibuiDetail shibui;

    private Map<String, Long> beaconEvents;
}