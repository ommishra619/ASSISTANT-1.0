package com.example.offlineassistant

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

object DeviceOwnerManager {
    fun isDeviceOwner(context: Context): Boolean {
        val policyManager = context.getSystemService(DevicePolicyManager::class.java)
        return policyManager.isDeviceOwnerApp(context.packageName)
    }

    fun statusMessage(context: Context): String {
        val component = ComponentName(context, AssistantDeviceAdminReceiver::class.java)
        val policyManager = context.getSystemService(DevicePolicyManager::class.java)
        return when {
            policyManager.isDeviceOwnerApp(context.packageName) ->
                "Device Owner active. Grant the assistant permissions, then enable notification and accessibility access in Settings."
            policyManager.isAdminActive(component) ->
                "Device Admin active, but not Device Owner. Managed-device features require initial-setup provisioning."
            else ->
                "Device Owner inactive. Provision this app on a factory-reset device or emulator during Android setup."
        }
    }
}
