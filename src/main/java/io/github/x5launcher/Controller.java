package io.github.x5launcher;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

/** Recognises the GameSir X5 Lite by its USB product name. */
final class Controller {
    // Keep in step with res/xml/device_filter.xml.
    static final String PRODUCT_NAME = "GameSir-X5 Lite";

    private Controller() {}

    static boolean matches(UsbDevice device) {
        return PRODUCT_NAME.equals(device.getProductName());
    }

    static boolean isConnected(Context context) {
        UsbManager usb = context.getSystemService(UsbManager.class);
        if (usb == null) return false;
        for (UsbDevice device : usb.getDeviceList().values()) {
            if (matches(device)) return true;
        }
        return false;
    }
}
