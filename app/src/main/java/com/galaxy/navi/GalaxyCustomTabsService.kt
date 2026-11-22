package com.galaxy.navi

import android.net.Uri
import android.os.Bundle
import androidx.browser.customtabs.*

class GalaxyCustomTabsService : CustomTabsService() {
    override fun warmup(flags: Long) = true
    override fun newSession(token: CustomTabsSessionToken) = true
    override fun mayLaunchUrl(token: CustomTabsSessionToken, url: Uri?, extras: Bundle?, bundles: MutableList<Bundle>?) = true
    override fun extraCommand(cmd: String, args: Bundle?): Bundle? = null
    override fun updateVisuals(token: CustomTabsSessionToken, bundle: Bundle?) = true
    override fun requestPostMessageChannel(token: CustomTabsSessionToken, origin: Uri) = false
    override fun postMessage(token: CustomTabsSessionToken, msg: String, extras: Bundle?) = RESULT_FAILURE_DISALLOWED
    override fun validateRelationship(token: CustomTabsSessionToken, rel: Int, origin: Uri, extras: Bundle?) = true
    override fun receiveFile(token: CustomTabsSessionToken, uri: Uri, purpose: Int, extras: Bundle?) = false
}
