package edu.internet2.tier.shibboleth.admin.ui.beacon;

import lombok.Data;

@Data
public class BeaconDetail {
    private String msgType = "TIERBEACON";
    private String msgName = "TIER";
    private String msgVersion = "1.0";

    private String tbProduct;
    private String tbProductVersion;
    private String tbTIERRelease;
    private String tbMaintainer = "Unicon";

    private ShibuiDetail shibui;
}

//    "tbProduct": "ShibUI (shibui.beacon.productName)",
//    "tbProductVersion": "1.17.4 (can we get this from the app?)",
//    "tbTIERRelease": "(if the TAP container: 1.17.4; if the Unicon package, INTERNAL_1.17.4)",